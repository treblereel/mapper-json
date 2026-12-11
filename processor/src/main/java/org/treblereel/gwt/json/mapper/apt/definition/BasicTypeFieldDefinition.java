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
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.Statement;
import javax.lang.model.type.TypeMirror;
import org.treblereel.gwt.json.mapper.apt.context.GenerationContext;

public class BasicTypeFieldDefinition extends FieldDefinition {

  protected BasicTypeFieldDefinition(TypeMirror property, GenerationContext context) {
    super(property, context);
  }

  @Override
  public Expression getValueDeserializer(PropertyDefinition field, CompilationUnit cu) {
    return getPropertyAccessor(field, cu);
  }

  @Override
  public Statement getFieldSerializer(PropertyDefinition field, CompilationUnit cu) {
    return new ExpressionStmt(
        new MethodCallExpr(new NameExpr("generator"), "write")
            .addArgument(new StringLiteralExpr(field.getName()))
            .addArgument(
                new MethodCallExpr(
                    new NameExpr("bean"), field.getGetter().getSimpleName().toString())));
  }

  private Expression getPropertyAccessor(PropertyDefinition field, CompilationUnit cu) {
    return new MethodCallExpr(getBuiltInDeserializer(field.getType().toString(), cu), "deserialize")
        .addArgument(
            new MethodCallExpr(new NameExpr("jsonObject"), "get")
                .addArgument(new StringLiteralExpr(field.getName())))
        .addArgument(new NameExpr("ctx"));
  }
}
