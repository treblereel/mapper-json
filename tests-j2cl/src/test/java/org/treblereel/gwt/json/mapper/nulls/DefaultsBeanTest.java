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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.j2cl.junit.apt.J2clTestInput;
import org.junit.Test;

@J2clTestInput(DefaultsBeanTest.class)
public class DefaultsBeanTest {

  private final DefaultsBean_JsonMapperImpl mapper = DefaultsBean_JsonMapperImpl.INSTANCE;

  @Test
  public void testExplicitNullOverwritesDefault() {
    DefaultsBean result = mapper.fromJSON("{\"name\":null,\"count\":null,\"tags\":null}");
    assertNull(result.getName());
    assertNull(result.getCount());
    assertNull(result.getTags());
  }

  @Test
  public void testMissingPropertyKeepsDefault() {
    DefaultsBean result = mapper.fromJSON("{\"name\":null}");
    assertNull(result.getName());
    assertEquals(Integer.valueOf(1), result.getCount());
    assertEquals(5, result.getPrimitive());
    assertEquals("[a]", result.getTags().toString());
  }

  @Test
  public void testNullInNestedBean() {
    DefaultsBean result = mapper.fromJSON("{\"nested\":{\"name\":null,\"count\":7}}");
    assertEquals("default", result.getName());
    assertNull(result.getNested().getName());
    assertEquals(Integer.valueOf(7), result.getNested().getCount());
  }
}
