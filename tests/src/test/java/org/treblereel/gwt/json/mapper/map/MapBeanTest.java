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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.j2cl.junit.apt.J2clTestInput;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import org.junit.Test;

@J2clTestInput(MapBeanTest.class)
public class MapBeanTest {

  private static final String JSON =
      "{\"amounts\":{\"7\":10.5},"
          + "\"beans\":{\"k1\":{\"name\":\"n1\",\"value\":1},\"k2\":{\"name\":\"n2\",\"value\":2}},"
          + "\"colorNames\":{\"first\":\"GREEN\"},"
          + "\"colors\":{\"RED\":1.5,\"BLUE\":2.5},"
          + "\"flags\":{\"a\":true,\"b\":false},"
          + "\"numbers\":{\"1\":\"one\",\"2\":\"two\"},"
          + "\"strings\":{\"a\":\"x\",\"b\":\"y\"}}";

  private final MapBean_JsonMapperImpl mapper = MapBean_JsonMapperImpl.INSTANCE;

  public static MapBean createBean() {
    MapBean bean = new MapBean();

    Map<String, String> strings = new LinkedHashMap<>();
    strings.put("a", "x");
    strings.put("b", "y");
    bean.setStrings(strings);

    Map<Integer, String> numbers = new LinkedHashMap<>();
    numbers.put(1, "one");
    numbers.put(2, "two");
    bean.setNumbers(numbers);

    Map<MapColor, Double> colors = new LinkedHashMap<>();
    colors.put(MapColor.RED, 1.5);
    colors.put(MapColor.BLUE, 2.5);
    bean.setColors(colors);

    Map<String, MapColor> colorNames = new LinkedHashMap<>();
    colorNames.put("first", MapColor.GREEN);
    bean.setColorNames(colorNames);

    TreeMap<String, MapValueBean> beans = new TreeMap<>();
    beans.put("k2", new MapValueBean("n2", 2));
    beans.put("k1", new MapValueBean("n1", 1));
    bean.setBeans(beans);

    HashMap<Long, BigDecimal> amounts = new HashMap<>();
    amounts.put(7L, new BigDecimal("10.5"));
    bean.setAmounts(amounts);

    TreeMap<Character, Boolean> flags = new TreeMap<>();
    flags.put('b', false);
    flags.put('a', true);
    bean.setFlags(flags);
    return bean;
  }

  @Test
  public void testSerialize() {
    assertEquals(JSON, mapper.toJSON(createBean()));
  }

  @Test
  public void testDeserialize() {
    MapBean result = mapper.fromJSON(JSON);
    assertEquals(createBean(), result);

    assertTrue(result.getStrings() instanceof LinkedHashMap);
    assertTrue(result.getBeans() instanceof TreeMap);
    assertTrue(result.getAmounts() instanceof HashMap);
    assertTrue(result.getFlags() instanceof TreeMap);
    assertEquals("[a, b]", result.getStrings().keySet().toString());
  }

  @Test
  public void testRoundTrip() {
    MapBean bean = createBean();
    assertEquals(bean, mapper.fromJSON(mapper.toJSON(bean)));
  }

  @Test
  public void testNullValue() {
    MapBean bean = new MapBean();
    Map<String, String> strings = new LinkedHashMap<>();
    strings.put("a", null);
    strings.put("b", "y");
    bean.setStrings(strings);

    String json = mapper.toJSON(bean);
    assertEquals("{\"strings\":{\"a\":null,\"b\":\"y\"}}", json);

    MapBean result = mapper.fromJSON(json);
    assertTrue(result.getStrings().containsKey("a"));
    assertNull(result.getStrings().get("a"));
    assertEquals("y", result.getStrings().get("b"));
  }

  @Test
  public void testEmptyMap() {
    MapBean bean = new MapBean();
    bean.setStrings(new LinkedHashMap<>());

    String json = mapper.toJSON(bean);
    assertEquals("{\"strings\":{}}", json);
    assertTrue(mapper.fromJSON(json).getStrings().isEmpty());
  }

  @Test
  public void testNullMap() {
    assertEquals("{}", mapper.toJSON(new MapBean()));
    assertNull(mapper.fromJSON("{}").getStrings());
    assertNull(mapper.fromJSON("{\"strings\":null}").getStrings());
  }

  @Test
  public void testUnknownEnumKey() {
    try {
      mapper.fromJSON("{\"colors\":{\"PINK\":1.0}}");
      fail("an unknown enum constant must be rejected");
    } catch (IllegalArgumentException expected) {
      // expected
    }
  }
}
