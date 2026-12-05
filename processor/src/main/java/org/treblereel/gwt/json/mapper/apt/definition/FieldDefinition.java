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
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.Statement;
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
}
