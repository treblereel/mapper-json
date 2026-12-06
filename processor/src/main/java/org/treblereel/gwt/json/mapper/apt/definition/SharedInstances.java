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
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.Type;
import java.util.Locale;
import java.util.Optional;

/**
 * Stateless (de)serializers, i.e. the built-in ones and the enum ones, are created once per
 * generated class and kept in its {@code private static final} fields.
 *
 * <p>Only (de)serializers that don't refer to other generated classes are shared: a static field
 * referring to the {@code INSTANCE} of another generated class could observe it uninitialized if
 * the beans refer to each other.
 */
final class SharedInstances {

  private SharedInstances() {}

  static boolean isShared(Expression expression) {
    return expression instanceof NameExpr;
  }

  static Expression share(CompilationUnit cu, ObjectCreationExpr creation) {
    ClassOrInterfaceDeclaration declaration = (ClassOrInterfaceDeclaration) cu.getType(0);
    String initializer = creation.toString();

    String base = fieldName(creation.getType());
    String name = base;
    for (int i = 2; ; i++) {
      Optional<VariableDeclarator> existing = findField(declaration, name);
      if (!existing.isPresent()) {
        break;
      }
      if (existing
          .get()
          .getInitializer()
          .map(Expression::toString)
          .orElse("")
          .equals(initializer)) {
        return new NameExpr(name);
      }
      name = base + "_" + i;
    }

    declaration.addFieldWithInitializer(
        creation.getType().clone(),
        name,
        creation,
        Modifier.Keyword.PRIVATE,
        Modifier.Keyword.STATIC,
        Modifier.Keyword.FINAL);
    return new NameExpr(name);
  }

  private static Optional<VariableDeclarator> findField(
      ClassOrInterfaceDeclaration declaration, String name) {
    return declaration.getFields().stream()
        .map(FieldDeclaration::getVariables)
        .flatMap(variables -> variables.stream())
        .filter(variable -> variable.getNameAsString().equals(name))
        .findFirst();
  }

  /** {@code ListDeserializer<String>} becomes {@code LIST_DESERIALIZER_STRING}. */
  private static String fieldName(ClassOrInterfaceType type) {
    StringBuilder name = new StringBuilder(toConstantCase(type.getNameAsString()));
    type.getTypeArguments()
        .ifPresent(
            arguments -> {
              for (Type argument : arguments) {
                name.append('_').append(toConstantCase(argument.asString()));
              }
            });
    return name.toString();
  }

  private static String toConstantCase(String name) {
    String simpleName = name.replaceAll("<.*>", "");
    simpleName = simpleName.substring(simpleName.lastIndexOf('.') + 1);
    return simpleName
        .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
        .replaceAll("[^A-Za-z0-9_]", "_")
        .toUpperCase(Locale.ROOT);
  }
}
