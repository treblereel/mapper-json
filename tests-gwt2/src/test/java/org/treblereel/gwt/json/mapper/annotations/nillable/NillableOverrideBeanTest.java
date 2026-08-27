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

package org.treblereel.gwt.json.mapper.annotations.nillable;

import com.google.gwt.junit.client.GWTTestCase;

public class NillableOverrideBeanTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  NillableOverrideBean_JsonMapperImpl mapper = NillableOverrideBean_JsonMapperImpl.INSTANCE;

  public void testAllNulls() {
    NillableOverrideBean bean = new NillableOverrideBean();
    String result = mapper.toJSON(bean);
    // class-level @JsonbNillable fields should appear as null
    assertTrue(result.contains("\"nillableName\":null"));
    assertTrue(result.contains("\"nillableNumber\":null"));
    assertTrue(result.contains("\"nillableColor\":null"));
    // @JsonbNillable(false) fields should NOT appear when null
    assertFalse(result.contains("\"nonNillableName\""));
    assertFalse(result.contains("\"nonNillableNumber\""));
    assertFalse(result.contains("\"nonNillableColor\""));
  }

  public void testWithValues() {
    NillableOverrideBean bean = new NillableOverrideBean();
    bean.setNillableName("hello");
    bean.setNonNillableName("world");
    bean.setNillableNumber(1);
    bean.setNonNillableNumber(2);
    bean.setNillableColor(Color.RED);
    bean.setNonNillableColor(Color.BLUE);

    String result = mapper.toJSON(bean);
    NillableOverrideBean from = mapper.fromJSON(result);
    assertEquals(bean, from);
  }

  public void testRoundTripWithNulls() {
    NillableOverrideBean bean = new NillableOverrideBean();
    bean.setNillableName("test");
    // leave nillableNumber and nillableColor as null
    String result = mapper.toJSON(bean);
    NillableOverrideBean from = mapper.fromJSON(result);
    assertEquals(bean, from);
  }
}
