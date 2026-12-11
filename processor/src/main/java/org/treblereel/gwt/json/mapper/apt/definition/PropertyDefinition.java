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

import jakarta.json.bind.annotation.JsonbNillable;
import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.json.bind.annotation.JsonbTransient;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.ElementFilter;
import org.treblereel.gwt.json.mapper.apt.context.GenerationContext;

public class PropertyDefinition {

  private final VariableElement property;
  private final GenerationContext context;

  public PropertyDefinition(VariableElement property, GenerationContext context) {
    this.property = property;
    this.context = context;
  }

  public String getName() {
    if (property.getAnnotation(JsonbProperty.class) != null
        && !property.getAnnotation(JsonbProperty.class).value().isEmpty()) {
      return property.getAnnotation(JsonbProperty.class).value();
    }
    VariableElement component = getRecordComponentField();
    if (component != null) {
      return new PropertyDefinition(component, context).getName();
    }
    return property.getSimpleName().toString();
  }

  /** A transient component of a record is not read: its constructor parameter gets no value. */
  public boolean isTransient() {
    if (property.getAnnotation(JsonbTransient.class) != null) {
      return true;
    }
    VariableElement component = getRecordComponentField();
    return component != null && component.getAnnotation(JsonbTransient.class) != null;
  }

  /**
   * @return true if the property is a parameter of the canonical constructor of a record
   */
  public boolean isRecordComponentParameter() {
    return getRecordComponentField() != null;
  }

  /**
   * A parameter of the canonical constructor of a record stands for the component of the same name:
   * a hand written canonical constructor does not get the annotations of the components.
   *
   * @return the field of the component, null if the property is not such a parameter
   */
  private VariableElement getRecordComponentField() {
    if (property.getKind() != ElementKind.PARAMETER
        || property.getEnclosingElement().getKind() != ElementKind.CONSTRUCTOR) {
      return null;
    }
    TypeElement type = (TypeElement) property.getEnclosingElement().getEnclosingElement();
    if (!context.getTypeUtils().isRecord(type)
        || !property
            .getEnclosingElement()
            .equals(context.getTypeUtils().getCanonicalConstructor(type))) {
      return null;
    }
    return ElementFilter.fieldsIn(type.getEnclosedElements()).stream()
        .filter(field -> field.getSimpleName().contentEquals(property.getSimpleName()))
        .findFirst()
        .orElse(null);
  }

  public TypeMirror getType() {
    return property.asType();
  }

  public ExecutableElement getGetter() {
    return context.getTypeUtils().getGetter(property);
  }

  public ExecutableElement getSetter() {
    return context.getTypeUtils().getSetter(property);
  }

  public VariableElement getVariableElement() {
    return property;
  }

  public boolean isNillable() {
    JsonbNillable fieldAnnotation = property.getAnnotation(JsonbNillable.class);
    if (fieldAnnotation != null) {
      return fieldAnnotation.value();
    }

    Element enclosing = property.getEnclosingElement();
    JsonbNillable classAnnotation = enclosing.getAnnotation(JsonbNillable.class);
    if (classAnnotation != null) {
      return classAnnotation.value();
    }

    PackageElement pkg = context.getProcessingEnv().getElementUtils().getPackageOf(enclosing);
    JsonbNillable packageAnnotation = pkg.getAnnotation(JsonbNillable.class);
    if (packageAnnotation != null) {
      return packageAnnotation.value();
    }

    return false;
  }
}
