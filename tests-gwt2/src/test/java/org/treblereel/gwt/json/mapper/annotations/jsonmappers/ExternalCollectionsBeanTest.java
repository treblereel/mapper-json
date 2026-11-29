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
import java.util.Arrays;
import java.util.HashSet;

public class ExternalCollectionsBeanTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  ExternalCollectionsBean_JsonMapperImpl mapper = ExternalCollectionsBean_JsonMapperImpl.INSTANCE;

  public void testSerializeWithValues() {
    ExternalCollectionsBean bean = new ExternalCollectionsBean();
    bean.setItems(Arrays.asList("a", "b", "c"));
    bean.setNumbers(new HashSet<>(Arrays.asList(1, 2, 3)));

    String json = mapper.toJSON(bean);
    assertTrue(json.contains("\"items\""));
    assertTrue(json.contains("\"numbers\""));
  }

  public void testRoundTrip() {
    ExternalCollectionsBean bean = new ExternalCollectionsBean();
    bean.setItems(Arrays.asList("hello", "world"));
    bean.setNumbers(new HashSet<>(Arrays.asList(10, 20)));

    String json = mapper.toJSON(bean);
    ExternalCollectionsBean from = mapper.fromJSON(json);
    assertEquals(bean, from);
  }

  public void testNullCollections() {
    ExternalCollectionsBean bean = new ExternalCollectionsBean();
    String json = mapper.toJSON(bean);
    ExternalCollectionsBean from = mapper.fromJSON(json);
    assertNull(from.getItems());
    assertNull(from.getNumbers());
  }

  public void testSingleElementCollections() {
    ExternalCollectionsBean bean = new ExternalCollectionsBean();
    bean.setItems(Arrays.asList("only"));
    bean.setNumbers(new HashSet<>(Arrays.asList(42)));

    String json = mapper.toJSON(bean);
    ExternalCollectionsBean from = mapper.fromJSON(json);
    assertEquals(1, from.getItems().size());
    assertEquals("only", from.getItems().get(0));
    assertEquals(1, from.getNumbers().size());
    assertTrue(from.getNumbers().contains(42));
  }
}
