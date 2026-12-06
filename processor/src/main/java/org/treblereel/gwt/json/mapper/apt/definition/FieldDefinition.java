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
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.google.auto.common.MoreTypes;
import jakarta.json.bind.annotation.JsonbTypeInfo;
import javax.lang.model.element.ElementKind;
import javax.lang.model.type.TypeMirror;
import org.treblereel.gwt.json.mapper.apt.context.GenerationContext;

public abstract class FieldDefinition {

  protected final GenerationContext context;
  protected final TypeMirror property;

  protected FieldDefinition(TypeMirror property, GenerationContext context) {
    this.context = context;
    this.property = property;
  }

  /** Statement that reads the property from {@code jsonObject} and passes it to the setter. */
  public Statement getFieldDeserializer(PropertyDefinition field, CompilationUnit cu) {
    return new ExpressionStmt(
        new MethodCallExpr(new NameExpr("bean"), field.getSetter().getSimpleName().toString())
            .addArgument(getValueDeserializer(field, cu)));
  }

  /**
   * Expression that reads the property from {@code jsonObject}. Used as a setter argument and as a
   * {@code @JsonbCreator} parameter value.
   */
  public abstract Expression getValueDeserializer(PropertyDefinition field, CompilationUnit cu);

  public abstract Statement getFieldSerializer(PropertyDefinition field, CompilationUnit cu);

  /** Generated bean (de)serializers are stateless, so the shared instance is used. */
  protected static Expression instanceOf(String qualifiedName) {
    return new FieldAccessExpr(new NameExpr(qualifiedName), "INSTANCE");
  }

  /**
   * Deserializer of an element of a collection, an array or a map value.
   *
   * @param field the property, its {@code @JsonbTypeDeserializer} applies to the elements
   */
  protected Expression getElementDeserializer(
      TypeMirror type, PropertyDefinition field, CompilationUnit cu) {
    if (context.getTypeRegistry().has(type)) {
      return getBuiltInDeserializer(type.toString(), cu);
    } else if (context.getTypeUtils().isJsonbTypeSerializer(field.getVariableElement())) {
      return new JsonbTypeSerFieldDefinition(type, context)
          .getFieldDeserializerCreationExpr(field, cu);
    } else if (MoreTypes.asTypeElement(type).getAnnotation(JsonbTypeInfo.class) != null) {
      return new JsonbTypeInfoDefinition(
              MoreTypes.asTypeElement(type).getAnnotation(JsonbTypeInfo.class), type, context)
          .getDeserializerCreationExpr(type, cu);
    } else if (MoreTypes.asTypeElement(type).getKind().equals(ElementKind.ENUM)) {
      return new EnumBeanFieldDefinition(type, context).getDeserializerCreationExpr(cu);
    } else if (context.getTypeUtils().isJsonbTypeSerializer(type)) {
      return new JsonbTypeSerFieldDefinition(type, context)
          .getFieldDeserializerCreationExpr(field, cu);
    }
    return instanceOf(
        context
            .getTypeUtils()
            .getJsonDeserializerImplQualifiedName(MoreTypes.asTypeElement(type), cu));
  }

  /**
   * Serializer of an element of a collection, an array or a map value.
   *
   * @param field the property, its {@code @JsonbTypeSerializer} applies to the elements
   */
  protected Expression getElementSerializer(
      TypeMirror type, PropertyDefinition field, CompilationUnit cu) {
    if (context.getTypeRegistry().has(type)) {
      return getBuiltInSerializer(type.toString(), cu);
    } else if (context.getTypeUtils().isJsonbTypeSerializer(field.getVariableElement())) {
      return new JsonbTypeSerFieldDefinition(type, context)
          .getFieldSerializerCreationExpr(field, cu);
    } else if (MoreTypes.asTypeElement(type).getAnnotation(JsonbTypeInfo.class) != null) {
      return new JsonbTypeInfoDefinition(
              MoreTypes.asTypeElement(type).getAnnotation(JsonbTypeInfo.class), type, context)
          .getSerializerCreationExpr(cu);
    } else if (MoreTypes.asTypeElement(type).getKind().equals(ElementKind.ENUM)) {
      return new EnumBeanFieldDefinition(type, context).getSerializerCreationExpr(cu);
    } else if (context.getTypeUtils().isJsonbTypeSerializer(type)) {
      return new JsonbTypeSerFieldDefinition(type, context)
          .getFieldSerializerCreationExpr(field, cu);
    }
    return instanceOf(
        context.getTypeUtils().getJsonSerializerImplQualifiedName(MoreTypes.asTypeElement(type)));
  }

  /** Shared instance of the built-in deserializer registered for the type. */
  protected Expression getBuiltInDeserializer(String type, CompilationUnit cu) {
    return share(
        cu,
        new ObjectCreationExpr()
            .setType(
                context.getTypeRegistry().getDeserializer(type).getQualifiedName().toString()));
  }

  /** Shared instance of the built-in serializer registered for the type. */
  protected Expression getBuiltInSerializer(String type, CompilationUnit cu) {
    return share(
        cu,
        new ObjectCreationExpr()
            .setType(context.getTypeRegistry().getSerializer(type).getQualifiedName().toString()));
  }

  /**
   * Wraps the (de)serializer of the elements, e.g. into a collection deserializer: the wrapper is
   * shared only if the element (de)serializer is.
   */
  protected static Expression shareIfElementShared(
      CompilationUnit cu, ObjectCreationExpr creation, Expression element) {
    return SharedInstances.isShared(element) ? share(cu, creation) : creation;
  }

  protected static Expression share(CompilationUnit cu, ObjectCreationExpr creation) {
    return SharedInstances.share(cu, creation);
  }
}
