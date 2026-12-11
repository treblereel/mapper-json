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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.j2cl.junit.apt.J2clTestInput;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashSet;
import org.junit.Test;

@J2clTestInput(CreatorWithCollectionsBeanTest.class)
public class CreatorWithCollectionsBeanTest {

  private final CreatorWithCollectionsBean_JsonMapperImpl mapper =
      CreatorWithCollectionsBean_JsonMapperImpl.INSTANCE;

  private static CreatorInnerBean inner(String value, Integer number) {
    CreatorInnerBean bean = new CreatorInnerBean();
    bean.setValue(value);
    bean.setNumber(number);
    return bean;
  }

  @Test
  public void testRoundTrip() {
    CreatorWithCollectionsBean bean =
        new CreatorWithCollectionsBean(
            Arrays.asList("a", "b"),
            new int[] {1, 2, 3},
            new String[] {"x", "y"},
            Arrays.asList(inner("one", 1), inner("two", 2)),
            new CreatorInnerBean[] {inner("three", 3)},
            new LinkedHashSet<>(Arrays.asList(CreatorColor.RED, CreatorColor.BLUE)),
            new BigDecimal("10.50"));

    CreatorWithCollectionsBean result = mapper.fromJSON(mapper.toJSON(bean));

    assertEquals(bean.getNames(), result.getNames());
    assertArrayEquals(bean.getNumbers(), result.getNumbers());
    assertArrayEquals(bean.getTags(), result.getTags());
    assertEquals(bean.getInners(), result.getInners());
    assertArrayEquals(bean.getInnerArray(), result.getInnerArray());
    assertEquals(bean.getColors(), result.getColors());
    assertEquals(bean.getAmount(), result.getAmount());
  }

  @Test
  public void testDeserialize() {
    CreatorWithCollectionsBean result =
        mapper.fromJSON(
            "{\"names\":[\"a\"],\"numbers\":[7],\"inners\":[{\"value\":\"v\",\"number\":5}],"
                + "\"colors\":[\"GREEN\"],\"amount\":1.25}");

    assertEquals(Arrays.asList("a"), result.getNames());
    assertArrayEquals(new int[] {7}, result.getNumbers());
    assertNull(result.getTags());
    assertEquals(Arrays.asList(inner("v", 5)), result.getInners());
    assertNull(result.getInnerArray());
    assertEquals(new LinkedHashSet<>(Arrays.asList(CreatorColor.GREEN)), result.getColors());
    assertEquals(new BigDecimal("1.25"), result.getAmount());
  }
}
