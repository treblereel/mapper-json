/*
 * Copyright © 2020 Treblereel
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
package org.treblereel.gwt.json.mapper.apt.context;

import com.google.auto.common.MoreTypes;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import org.treblereel.gwt.json.mapper.apt.definition.BeanDefinition;
import org.treblereel.gwt.json.mapper.apt.definition.FieldDefinitionFactory;
import org.treblereel.gwt.json.mapper.apt.utils.TypeRegistry;
import org.treblereel.gwt.json.mapper.apt.utils.TypeUtils;

/**
 * @author Dmitrii Tikhomirov Created by treblereel 3/11/20
 */
public class GenerationContext {

  private final RoundEnvironment roundEnvironment;
  private final ProcessingEnvironment processingEnv;
  private final TypeRegistry typeRegistry;
  private final TypeUtils typeUtils;
  // keyed by the qualified name: TypeMirror has no equals/hashCode contract, the insertion order
  // keeps the generation deterministic
  private final Map<String, BeanDefinition> beans = new LinkedHashMap<>();

  private final FieldDefinitionFactory fieldDefinitionFactory;

  private final String generationDate;

  public GenerationContext(RoundEnvironment roundEnvironment, ProcessingEnvironment processingEnv) {
    this(roundEnvironment, processingEnv, now());
  }

  public GenerationContext(
      RoundEnvironment roundEnvironment,
      ProcessingEnvironment processingEnv,
      String generationDate) {
    this.generationDate = generationDate;
    this.processingEnv = processingEnv;
    this.roundEnvironment = roundEnvironment;
    this.typeRegistry = new TypeRegistry(this);
    this.typeUtils = new TypeUtils(this);
    this.fieldDefinitionFactory = new FieldDefinitionFactory(this);
  }

  public RoundEnvironment getRoundEnvironment() {
    return roundEnvironment;
  }

  public ProcessingEnvironment getProcessingEnv() {
    return processingEnv;
  }

  public TypeRegistry getTypeRegistry() {
    return typeRegistry;
  }

  public TypeUtils getTypeUtils() {
    return typeUtils;
  }

  public BeanDefinition getBeanDefinition(TypeMirror type) {
    return addBeanDefinition(MoreTypes.asTypeElement(type));
  }

  public BeanDefinition addBeanDefinition(TypeElement type) {
    return beans.computeIfAbsent(
        type.getQualifiedName().toString(), name -> new BeanDefinition(type, this));
  }

  public Collection<BeanDefinition> getBeans() {
    return beans.values();
  }

  public FieldDefinitionFactory getFieldDefinitionFactory() {
    return fieldDefinitionFactory;
  }

  /** ISO-8601 time of the compilation, written to {@code @Generated(date = ...)}. */
  public String getGenerationDate() {
    return generationDate;
  }

  public static String now() {
    return OffsetDateTime.now()
        .truncatedTo(ChronoUnit.SECONDS)
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
  }
}
