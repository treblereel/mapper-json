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

import com.github.javaparser.StaticJavaParser;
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
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;
import javax.lang.model.element.ElementKind;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import org.treblereel.gwt.json.mapper.apt.context.GenerationContext;
import org.treblereel.gwt.json.mapper.apt.exception.GenerationException;
import org.treblereel.gwt.json.mapper.internal.deserializer.map.MapJsonDeserializer;
import org.treblereel.gwt.json.mapper.internal.serializer.map.MapJsonSerializer;

/**
 * A {@link Map} property is written as a JSON object, its keys become the property names.
 *
 * <p>Supported keys: {@code String}, boxed primitives, {@code BigDecimal}, {@code BigInteger} and
 * enums. Supported values: whatever is supported as a collection element, i.e. simple types, enums,
 * beans, polymorphic types and types with {@code @JsonbTypeSerializer}.
 */
public class MapFieldDefinition extends FieldDefinition {

  private static final Map<String, String> FACTORIES = new HashMap<>();

  private static final Map<String, String> KEY_DESERIALIZERS = new HashMap<>();

  static {
    FACTORIES.put(Map.class.getCanonicalName(), LinkedHashMap.class.getCanonicalName());
    FACTORIES.put(LinkedHashMap.class.getCanonicalName(), LinkedHashMap.class.getCanonicalName());
    FACTORIES.put(HashMap.class.getCanonicalName(), HashMap.class.getCanonicalName());
    FACTORIES.put(SortedMap.class.getCanonicalName(), TreeMap.class.getCanonicalName());
    FACTORIES.put(NavigableMap.class.getCanonicalName(), TreeMap.class.getCanonicalName());
    FACTORIES.put(TreeMap.class.getCanonicalName(), TreeMap.class.getCanonicalName());

    KEY_DESERIALIZERS.put(String.class.getCanonicalName(), "key -> key");
    KEY_DESERIALIZERS.put(Character.class.getCanonicalName(), "key -> key.charAt(0)");
    for (Class<?> type :
        new Class<?>[] {
          Boolean.class,
          Byte.class,
          Short.class,
          Integer.class,
          Long.class,
          Float.class,
          Double.class
        }) {
      KEY_DESERIALIZERS.put(type.getCanonicalName(), type.getCanonicalName() + "::valueOf");
    }
    KEY_DESERIALIZERS.put(BigDecimal.class.getCanonicalName(), "java.math.BigDecimal::new");
    KEY_DESERIALIZERS.put(BigInteger.class.getCanonicalName(), "java.math.BigInteger::new");
  }

  protected MapFieldDefinition(TypeMirror property, GenerationContext context) {
    super(property, context);
  }

  @Override
  public Expression getValueDeserializer(PropertyDefinition field, CompilationUnit cu) {
    TypeMirror keyType = getKeyType(field);
    TypeMirror valueType = getValueType(field);
    cu.addImport(MapJsonDeserializer.class);

    Expression valueDeserializer = getElementDeserializer(valueType, field, cu);
    ClassOrInterfaceType type =
        new ClassOrInterfaceType()
            .setName(MapJsonDeserializer.class.getSimpleName())
            .setTypeArguments(
                new ClassOrInterfaceType().setName(field.getType().toString()),
                new ClassOrInterfaceType().setName(keyType.toString()),
                new ClassOrInterfaceType().setName(valueType.toString()));
    ObjectCreationExpr creation =
        new ObjectCreationExpr()
            .setType(type)
            .addArgument(getKeyDeserializer(keyType, cu))
            .addArgument(valueDeserializer)
            .addArgument(new NameExpr(getFactory(field) + "::new"));

    return new MethodCallExpr(shareIfElementShared(cu, creation, valueDeserializer), "deserialize")
        .addArgument(
            new MethodCallExpr(new NameExpr("jsonObject"), "getJsonObject")
                .addArgument(new StringLiteralExpr(field.getName())))
        .addArgument(new NameExpr("ctx"));
  }

  @Override
  public Statement getFieldSerializer(PropertyDefinition field, CompilationUnit cu) {
    TypeMirror keyType = getKeyType(field);
    TypeMirror valueType = getValueType(field);
    cu.addImport(MapJsonSerializer.class);

    Expression valueSerializer = getElementSerializer(valueType, field, cu);
    ClassOrInterfaceType type =
        new ClassOrInterfaceType()
            .setName(MapJsonSerializer.class.getSimpleName())
            .setTypeArguments(
                new ClassOrInterfaceType().setName(keyType.toString()),
                new ClassOrInterfaceType().setName(valueType.toString()));
    ObjectCreationExpr creation =
        new ObjectCreationExpr()
            .setType(type)
            .addArgument(getKeySerializer(keyType, cu))
            .addArgument(valueSerializer);

    return new ExpressionStmt(
        new MethodCallExpr(shareIfElementShared(cu, creation, valueSerializer), "serialize")
            .addArgument(
                new MethodCallExpr(
                    new NameExpr("bean"), field.getGetter().getSimpleName().toString()))
            .addArgument(new StringLiteralExpr(field.getName()))
            .addArgument(new NameExpr("generator"))
            .addArgument(new NameExpr("ctx")));
  }

  private Expression getKeySerializer(TypeMirror keyType, CompilationUnit cu) {
    if (isEnum(keyType)) {
      return new EnumBeanFieldDefinition(keyType, context).getToStringFunction(cu);
    }
    return StaticJavaParser.parseExpression("java.util.Objects::toString");
  }

  private Expression getKeyDeserializer(TypeMirror keyType, CompilationUnit cu) {
    if (isEnum(keyType)) {
      // fails on an unknown constant, as the enum values do
      Expression enumDeserializer =
          new EnumBeanFieldDefinition(keyType, context).getDeserializerCreationExpr(cu);
      return StaticJavaParser.parseExpression("key -> " + enumDeserializer + ".getEnum(key)");
    }
    return StaticJavaParser.parseExpression(KEY_DESERIALIZERS.get(keyType.toString()));
  }

  private String getFactory(PropertyDefinition field) {
    String erasure = context.getProcessingEnv().getTypeUtils().erasure(field.getType()).toString();
    String factory = FACTORIES.get(erasure);
    if (factory == null) {
      throw error(
          field,
          "unsupported Map type "
              + erasure
              + ", use one of Map, HashMap, LinkedHashMap, SortedMap, NavigableMap, TreeMap");
    }
    return factory;
  }

  private TypeMirror getKeyType(PropertyDefinition field) {
    TypeMirror key = getTypeArguments(field).get(0);
    if (!(isEnum(key) || KEY_DESERIALIZERS.containsKey(key.toString()))) {
      throw error(
          field,
          "unsupported Map key type "
              + key
              + ", use String, a boxed primitive, BigDecimal, BigInteger or an enum");
    }
    return key;
  }

  private TypeMirror getValueType(PropertyDefinition field) {
    TypeMirror value = getTypeArguments(field).get(1);
    if (value.getKind() != TypeKind.DECLARED
        || context.getTypeUtils().isAssignableFrom(value, Collection.class)
        || context.getTypeUtils().isAssignableFrom(value, Map.class)
        || !((DeclaredType) value).getTypeArguments().isEmpty()
        || value.toString().equals(Object.class.getCanonicalName())) {
      throw error(
          field,
          "unsupported Map value type "
              + value
              + ", nested collections, maps, arrays, generic and Object values are not supported");
    }
    return value;
  }

  private List<? extends TypeMirror> getTypeArguments(PropertyDefinition field) {
    List<? extends TypeMirror> arguments = MoreTypes.asDeclared(field.getType()).getTypeArguments();
    if (arguments.size() != 2) {
      throw error(field, "a Map must declare its key and value types");
    }
    return arguments;
  }

  private boolean isEnum(TypeMirror type) {
    return type.getKind() == TypeKind.DECLARED
        && MoreTypes.asElement(type).getKind() == ElementKind.ENUM;
  }

  private GenerationException error(PropertyDefinition field, String message) {
    return new GenerationException(
        String.format(
            "%s.%s: %s",
            field.getVariableElement().getEnclosingElement(),
            field.getVariableElement().getSimpleName(),
            message),
        field.getVariableElement());
  }
}
