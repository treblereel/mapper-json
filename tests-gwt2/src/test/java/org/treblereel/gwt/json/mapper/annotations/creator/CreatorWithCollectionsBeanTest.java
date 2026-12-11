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

import com.google.gwt.junit.client.GWTTestCase;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashSet;

public class CreatorWithCollectionsBeanTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  private final CreatorWithCollectionsBean_JsonMapperImpl mapper =
      CreatorWithCollectionsBean_JsonMapperImpl.INSTANCE;

  private static CreatorInnerBean inner(String value, Integer number) {
    CreatorInnerBean bean = new CreatorInnerBean();
    bean.setValue(value);
    bean.setNumber(number);
    return bean;
  }

  public void testRoundTrip() {
    CreatorWithCollectionsBean bean =
        new CreatorWithCollectionsBean(
            Arrays.asList("a", "b"),
            new int[] {1, 2, 3},
            new String[] {"x", "y"},
            Arrays.asList(inner("one", 1), inner("two", 2)),
            new CreatorInnerBean[] {inner("three", 3)},
            new LinkedHashSet<>(Arrays.asList(CreatorColor.RED, CreatorColor.BLUE)),
            new BigDecimal("10.5"));

    CreatorWithCollectionsBean result = mapper.fromJSON(mapper.toJSON(bean));

    assertEquals(bean.getNames(), result.getNames());
    assertTrue(Arrays.equals(bean.getNumbers(), result.getNumbers()));
    assertTrue(Arrays.equals(bean.getTags(), result.getTags()));
    assertEquals(bean.getInners(), result.getInners());
    assertTrue(Arrays.equals(bean.getInnerArray(), result.getInnerArray()));
    assertEquals(bean.getColors(), result.getColors());
    assertEquals(bean.getAmount(), result.getAmount());
  }

  public void testDeserialize() {
    CreatorWithCollectionsBean result =
        mapper.fromJSON(
            "{\"names\":[\"a\"],\"numbers\":[7],\"inners\":[{\"value\":\"v\",\"number\":5}],"
                + "\"colors\":[\"GREEN\"],\"amount\":1.25}");

    assertEquals(Arrays.asList("a"), result.getNames());
    assertTrue(Arrays.equals(new int[] {7}, result.getNumbers()));
    assertNull(result.getTags());
    assertEquals(Arrays.asList(inner("v", 5)), result.getInners());
    assertNull(result.getInnerArray());
    assertEquals(new LinkedHashSet<>(Arrays.asList(CreatorColor.GREEN)), result.getColors());
    assertEquals(new BigDecimal("1.25"), result.getAmount());
  }
}
