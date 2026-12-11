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
package org.treblereel.gwt.json.mapper.inheritance;

import org.treblereel.gwt.json.mapper.annotation.JSONMapper;

@JSONMapper
public class ChildBean extends ParentBean {

  private String childFirst;
  private int childSecond;

  public String getChildFirst() {
    return childFirst;
  }

  public void setChildFirst(String childFirst) {
    this.childFirst = childFirst;
  }

  public int getChildSecond() {
    return childSecond;
  }

  public void setChildSecond(int childSecond) {
    this.childSecond = childSecond;
  }
}
