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

import com.google.gwt.junit.client.GWTTestCase;

public class DefaultsBeanTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  private final DefaultsBean_JsonMapperImpl mapper = DefaultsBean_JsonMapperImpl.INSTANCE;

  public void testExplicitNullOverwritesDefault() {
    DefaultsBean result = mapper.fromJSON("{\"name\":null,\"count\":null,\"tags\":null}");
    assertNull(result.getName());
    assertNull(result.getCount());
    assertNull(result.getTags());
  }

  public void testMissingPropertyKeepsDefault() {
    DefaultsBean result = mapper.fromJSON("{\"name\":null}");
    assertNull(result.getName());
    assertEquals(Integer.valueOf(1), result.getCount());
    assertEquals(5, result.getPrimitive());
    assertEquals("[a]", result.getTags().toString());
  }

  public void testNullInNestedBean() {
    DefaultsBean result = mapper.fromJSON("{\"nested\":{\"name\":null,\"count\":7}}");
    assertEquals("default", result.getName());
    assertNull(result.getNested().getName());
    assertEquals(Integer.valueOf(7), result.getNested().getCount());
  }
}
