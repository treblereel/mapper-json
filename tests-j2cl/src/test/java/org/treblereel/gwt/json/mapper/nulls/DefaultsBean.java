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
package org.treblereel.gwt.json.mapper.nulls;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.treblereel.gwt.json.mapper.annotation.JSONMapper;

/** Every property has a non-null default, an explicit JSON null must overwrite it. */
@JSONMapper
public class DefaultsBean {

  private String name = "default";
  private Integer count = 1;
  private int primitive = 5;
  private List<String> tags = new ArrayList<>(Arrays.asList("a"));
  private DefaultsBean nested;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Integer getCount() {
    return count;
  }

  public void setCount(Integer count) {
    this.count = count;
  }

  public int getPrimitive() {
    return primitive;
  }

  public void setPrimitive(int primitive) {
    this.primitive = primitive;
  }

  public List<String> getTags() {
    return tags;
  }

  public void setTags(List<String> tags) {
    this.tags = tags;
  }

  public DefaultsBean getNested() {
    return nested;
  }

  public void setNested(DefaultsBean nested) {
    this.nested = nested;
  }
}
