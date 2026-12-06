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

package org.treblereel.gwt.json.mapper.map;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;
import org.treblereel.gwt.json.mapper.annotation.JSONMapper;

@JSONMapper
public class MapBean {

  private Map<String, String> strings;
  private Map<Integer, String> numbers;
  private Map<MapColor, Double> colors;
  private Map<String, MapColor> colorNames;
  private TreeMap<String, MapValueBean> beans;
  private HashMap<Long, BigDecimal> amounts;
  private SortedMap<Character, Boolean> flags;

  public Map<String, String> getStrings() {
    return strings;
  }

  public void setStrings(Map<String, String> strings) {
    this.strings = strings;
  }

  public Map<Integer, String> getNumbers() {
    return numbers;
  }

  public void setNumbers(Map<Integer, String> numbers) {
    this.numbers = numbers;
  }

  public Map<MapColor, Double> getColors() {
    return colors;
  }

  public void setColors(Map<MapColor, Double> colors) {
    this.colors = colors;
  }

  public Map<String, MapColor> getColorNames() {
    return colorNames;
  }

  public void setColorNames(Map<String, MapColor> colorNames) {
    this.colorNames = colorNames;
  }

  public TreeMap<String, MapValueBean> getBeans() {
    return beans;
  }

  public void setBeans(TreeMap<String, MapValueBean> beans) {
    this.beans = beans;
  }

  public HashMap<Long, BigDecimal> getAmounts() {
    return amounts;
  }

  public void setAmounts(HashMap<Long, BigDecimal> amounts) {
    this.amounts = amounts;
  }

  public SortedMap<Character, Boolean> getFlags() {
    return flags;
  }

  public void setFlags(SortedMap<Character, Boolean> flags) {
    this.flags = flags;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof MapBean)) {
      return false;
    }
    MapBean that = (MapBean) o;
    return Objects.equals(strings, that.strings)
        && Objects.equals(numbers, that.numbers)
        && Objects.equals(colors, that.colors)
        && Objects.equals(colorNames, that.colorNames)
        && Objects.equals(beans, that.beans)
        && Objects.equals(amounts, that.amounts)
        && Objects.equals(flags, that.flags);
  }

  @Override
  public int hashCode() {
    return Objects.hash(strings, numbers, colors, colorNames, beans, amounts, flags);
  }
}
