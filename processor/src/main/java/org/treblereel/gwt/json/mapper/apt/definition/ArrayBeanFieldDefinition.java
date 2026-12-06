/*
 * Copyright © 2022 Treblereel
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.treblereel.gwt.json.mapper.apt.definition;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.CastExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.google.auto.common.MoreTypes;
import jakarta.json.bind.annotation.JsonbTypeInfo;
import javax.lang.model.element.ElementKind;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.TypeMirror;
import org.treblereel.gwt.json.mapper.apt.context.GenerationContext;
import org.treblereel.gwt.json.mapper.internal.deserializer.array.ArrayJsonDeserializer;
import org.treblereel.gwt.json.mapper.internal.serializer.array.ArrayBeanJsonSerializer;
import org.treblereel.gwt.json.mapper.internal.serializer.array.ArrayJsonSerializer;

public class ArrayBeanFieldDefinition extends FieldDefinition {

  public ArrayBeanFieldDefinition(TypeMirror property, GenerationContext context) {
    super(property, context);
  }

  @Override
  public Expression getValueDeserializer(PropertyDefinition field, CompilationUnit cu) {
    cu.addImport(ArrayJsonDeserializer.ArrayCreator.class);
    cu.addImport(ArrayJsonDeserializer.class);

    ArrayType arrayType = (ArrayType) property;

    if (arrayType.getComponentType().getKind().isPrimitive()) {
      return generatePrimitiveArrayDeserCall(field, arrayType, cu);
    }

    TypeMirror componentType = arrayType.getComponentType();
    Expression deser = getElementDeserializer(componentType, field, cu);

    ClassOrInterfaceType type = new ClassOrInterfaceType();
    type.setName(ArrayJsonDeserializer.class.getSimpleName());
    type.setTypeArguments(new ClassOrInterfaceType().setName(componentType.toString()));
    ObjectCreationExpr creation =
        new ObjectCreationExpr()
            .setType(type)
            .addArgument(deser)
            .addArgument(createArrayCreatorCall(componentType));

    return new MethodCallExpr(shareIfElementShared(cu, creation, deser), "deserialize")
        .addArgument(
            new MethodCallExpr(new NameExpr("jsonObject"), "getJsonArray")
                .addArgument(new StringLiteralExpr(field.getName())))
        .addArgument(new NameExpr("ctx"));
  }

  private Expression createArrayCreatorCall(TypeMirror array) {
    ClassOrInterfaceType typeOf =
        new ClassOrInterfaceType()
            .setName(ArrayJsonDeserializer.ArrayCreator.class.getSimpleName())
            .setTypeArguments(new ClassOrInterfaceType().setName(array.toString()));

    return new CastExpr()
        .setType(typeOf)
        .setExpression(
            new NameExpr(context.getProcessingEnv().getTypeUtils().erasure(array) + "[]::new"));
  }

  private Expression generatePrimitiveArrayDeserCall(
      PropertyDefinition field, ArrayType array, CompilationUnit cu) {
    return new MethodCallExpr(getBuiltInDeserializer(array.toString(), cu), "deserialize")
        .addArgument(
            new MethodCallExpr(new NameExpr("jsonObject"), "getJsonArray")
                .addArgument(new StringLiteralExpr(field.getName())))
        .addArgument(new NameExpr("ctx"));
  }

  @Override
  public Statement getFieldSerializer(PropertyDefinition field, CompilationUnit cu) {
    cu.addImport(ArrayJsonSerializer.class);
    cu.addImport(ArrayBeanJsonSerializer.class);

    ArrayType arrayType = (ArrayType) property;

    if (arrayType.getComponentType().getKind().isPrimitive()) {
      return generatePrimitiveArraySerCall(field, arrayType, cu);
    }

    TypeMirror componentType = arrayType.getComponentType();
    // simple types and enums are written as values, the rest as objects
    boolean values =
        context.getTypeRegistry().has(componentType)
            || (!context.getTypeUtils().isJsonbTypeSerializer(field.getVariableElement())
                && MoreTypes.asTypeElement(componentType).getAnnotation(JsonbTypeInfo.class) == null
                && MoreTypes.asTypeElement(componentType).getKind().equals(ElementKind.ENUM));

    ClassOrInterfaceType type = new ClassOrInterfaceType();
    type.setName(
        values
            ? ArrayJsonSerializer.class.getSimpleName()
            : ArrayBeanJsonSerializer.class.getSimpleName());
    type.setTypeArguments(new ClassOrInterfaceType().setName(componentType.toString()));

    Expression ser = getElementSerializer(componentType, field, cu);
    ObjectCreationExpr creation = new ObjectCreationExpr().setType(type).addArgument(ser);

    return new ExpressionStmt(
        new MethodCallExpr(shareIfElementShared(cu, creation, ser), "serialize")
            .addArgument(
                new MethodCallExpr(
                    new NameExpr("bean"), field.getGetter().getSimpleName().toString()))
            .addArgument(new StringLiteralExpr(field.getName()))
            .addArgument(new NameExpr("generator"))
            .addArgument(new NameExpr("ctx")));
  }

  private Statement generatePrimitiveArraySerCall(
      PropertyDefinition field, ArrayType array, CompilationUnit cu) {
    return new ExpressionStmt(
        new MethodCallExpr(getBuiltInSerializer(array.toString(), cu), "serialize")
            .addArgument(
                new MethodCallExpr(
                    new NameExpr("bean"), field.getGetter().getSimpleName().toString()))
            .addArgument(new StringLiteralExpr(field.getName()))
            .addArgument(new NameExpr("generator"))
            .addArgument(new NameExpr("ctx")));
  }
}
