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

package org.treblereel.gwt.json.mapper.annotations.jsonmappers;

import com.google.gwt.junit.client.GWTTestCase;

public class ExternalEnumBeanTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  ExternalEnumBean_JsonMapperImpl mapper = ExternalEnumBean_JsonMapperImpl.INSTANCE;

  public void testSerialize() {
    ExternalEnumBean bean = new ExternalEnumBean();
    bean.setLabel("favorite");
    bean.setColor(ExternalColor.BLUE);

    String result = mapper.toJSON(bean);
    assertTrue(result.contains("\"label\":\"favorite\""));
    assertTrue(result.contains("\"color\":\"BLUE\""));
  }

  public void testRoundTrip() {
    ExternalEnumBean bean = new ExternalEnumBean();
    bean.setLabel("test");
    bean.setColor(ExternalColor.RED);

    String json = mapper.toJSON(bean);
    ExternalEnumBean from = mapper.fromJSON(json);
    assertEquals(bean, from);
  }

  public void testNullEnum() {
    ExternalEnumBean bean = new ExternalEnumBean();
    bean.setLabel("no color");
    String json = mapper.toJSON(bean);
    ExternalEnumBean from = mapper.fromJSON(json);
    assertEquals("no color", from.getLabel());
    assertNull(from.getColor());
  }

  public void testAllEnumValues() {
    for (ExternalColor color : ExternalColor.values()) {
      ExternalEnumBean bean = new ExternalEnumBean();
      bean.setLabel(color.name());
      bean.setColor(color);
      String json = mapper.toJSON(bean);
      ExternalEnumBean from = mapper.fromJSON(json);
      assertEquals(bean, from);
    }
  }
}
