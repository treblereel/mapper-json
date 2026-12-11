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

import com.google.gwt.junit.client.GWTTestCase;

public class ChildBeanTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  private final ChildBean_JsonMapperImpl mapper = ChildBean_JsonMapperImpl.INSTANCE;

  public void testParentPropertiesGoFirst() {
    ChildBean bean = new ChildBean();
    bean.setChildFirst("c");
    bean.setChildSecond(2);
    bean.setParentFirst("p");
    bean.setShared("s");

    assertEquals(
        "{\"parentFirst\":\"p\",\"shared\":\"s\",\"childFirst\":\"c\",\"childSecond\":2}",
        mapper.toJSON(bean));
  }

  public void testRoundTrip() {
    ChildBean bean = new ChildBean();
    bean.setChildFirst("c");
    bean.setChildSecond(2);
    bean.setParentFirst("p");
    bean.setShared("s");

    ChildBean result = mapper.fromJSON(mapper.toJSON(bean));
    assertEquals("c", result.getChildFirst());
    assertEquals(2, result.getChildSecond());
    assertEquals("p", result.getParentFirst());
    assertEquals("s", result.getShared());
  }
}
