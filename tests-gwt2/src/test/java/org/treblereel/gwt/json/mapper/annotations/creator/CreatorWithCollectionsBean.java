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
package org.treblereel.gwt.json.mapper.annotations.creator;

import jakarta.json.bind.annotation.JsonbCreator;
import jakarta.json.bind.annotation.JsonbProperty;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.treblereel.gwt.json.mapper.annotation.JSONMapper;

@JSONMapper
public class CreatorWithCollectionsBean {

  private final List<String> names;
  private final int[] numbers;
  private final String[] tags;
  private final List<CreatorInnerBean> inners;
  private final CreatorInnerBean[] innerArray;
  private final Set<CreatorColor> colors;
  private final BigDecimal amount;

  @JsonbCreator
  public CreatorWithCollectionsBean(
      @JsonbProperty("names") List<String> names,
      @JsonbProperty("numbers") int[] numbers,
      @JsonbProperty("tags") String[] tags,
      @JsonbProperty("inners") List<CreatorInnerBean> inners,
      @JsonbProperty("innerArray") CreatorInnerBean[] innerArray,
      @JsonbProperty("colors") Set<CreatorColor> colors,
      @JsonbProperty("amount") BigDecimal amount) {
    this.names = names;
    this.numbers = numbers;
    this.tags = tags;
    this.inners = inners;
    this.innerArray = innerArray;
    this.colors = colors;
    this.amount = amount;
  }

  public List<String> getNames() {
    return names;
  }

  public int[] getNumbers() {
    return numbers;
  }

  public String[] getTags() {
    return tags;
  }

  public List<CreatorInnerBean> getInners() {
    return inners;
  }

  public CreatorInnerBean[] getInnerArray() {
    return innerArray;
  }

  public Set<CreatorColor> getColors() {
    return colors;
  }

  public BigDecimal getAmount() {
    return amount;
  }
}
