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

import static org.junit.Assert.assertEquals;

import com.google.j2cl.junit.apt.J2clTestInput;
import org.junit.Test;

@J2clTestInput(ChildBeanTest.class)
public class ChildBeanTest {

  private final ChildBean_JsonMapperImpl mapper = ChildBean_JsonMapperImpl.INSTANCE;

  @Test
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

  @Test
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
