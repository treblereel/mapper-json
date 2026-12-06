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
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.google.auto.common.MoreTypes;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import org.treblereel.gwt.json.mapper.apt.context.GenerationContext;
import org.treblereel.gwt.json.mapper.internal.serializer.collection.BoxedTypeCollectionJsonSerializer;
import org.treblereel.gwt.json.mapper.internal.serializer.collection.CollectionJsonSerializer;

public class CollectionsFieldDefinition extends FieldDefinition {

  protected CollectionsFieldDefinition(TypeMirror property, GenerationContext context) {
    super(property, context);
  }

  @Override
  public Expression getValueDeserializer(PropertyDefinition field, CompilationUnit cu) {
    TypeElement deserializer =
        context
            .getTypeRegistry()
            .getDeserializer(context.getProcessingEnv().getTypeUtils().erasure(property));
    cu.addImport(deserializer.getQualifiedName().toString());

    TypeMirror typeMirror = MoreTypes.asDeclared(field.getType()).getTypeArguments().get(0);
    Expression deser = getElementDeserializer(typeMirror, field, cu);

    ClassOrInterfaceType type = new ClassOrInterfaceType();
    type.setName(deserializer.getSimpleName().toString());
    type.setTypeArguments(new ClassOrInterfaceType().setName(typeMirror.toString()));
    ObjectCreationExpr creation = new ObjectCreationExpr().setType(type).addArgument(deser);

    return new MethodCallExpr(shareIfElementShared(cu, creation, deser), "deserialize")
        .addArgument(
            new MethodCallExpr(new NameExpr("jsonObject"), "getJsonArray")
                .addArgument(new StringLiteralExpr(field.getName())))
        .addArgument(new NameExpr("ctx"));
  }

  @Override
  public Statement getFieldSerializer(PropertyDefinition field, CompilationUnit cu) {
    TypeMirror typeMirror = MoreTypes.asDeclared(field.getType()).getTypeArguments().get(0);

    ClassOrInterfaceType type = new ClassOrInterfaceType();
    if (context.getTypeUtils().isBoxedTypeOrString(typeMirror)
        || MoreTypes.asTypeElement(typeMirror).getKind().equals(ElementKind.ENUM)) {
      cu.addImport(BoxedTypeCollectionJsonSerializer.class);
      type.setName(BoxedTypeCollectionJsonSerializer.class.getSimpleName());
    } else {
      cu.addImport(CollectionJsonSerializer.class);
      type.setName(CollectionJsonSerializer.class.getSimpleName());
    }
    type.setTypeArguments(new ClassOrInterfaceType().setName(typeMirror.toString()));

    Expression ser = getElementSerializer(typeMirror, field, cu);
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
}
