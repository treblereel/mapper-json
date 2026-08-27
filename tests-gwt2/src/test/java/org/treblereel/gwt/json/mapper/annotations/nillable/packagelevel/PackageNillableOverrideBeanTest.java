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

package org.treblereel.gwt.json.mapper.annotations.nillable.packagelevel;

import com.google.gwt.junit.client.GWTTestCase;

public class PackageNillableOverrideBeanTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  PackageNillableOverrideBean_JsonMapperImpl mapper =
      PackageNillableOverrideBean_JsonMapperImpl.INSTANCE;

  public void testAllNulls() {
    PackageNillableOverrideBean bean = new PackageNillableOverrideBean();
    String result = mapper.toJSON(bean);
    // class-level @JsonbNillable(false) overrides package-level @JsonbNillable
    // so null fields should NOT appear
    assertEquals("{}", result);
  }

  public void testWithValues() {
    PackageNillableOverrideBean bean = new PackageNillableOverrideBean();
    bean.setName("hello");
    bean.setNumber(42);

    String result = mapper.toJSON(bean);
    PackageNillableOverrideBean from = mapper.fromJSON(result);
    assertEquals(bean, from);
  }

  public void testRoundTrip() {
    PackageNillableOverrideBean bean = new PackageNillableOverrideBean();
    bean.setName("test");
    String result = mapper.toJSON(bean);
    PackageNillableOverrideBean from = mapper.fromJSON(result);
    assertEquals(bean, from);
  }
}
