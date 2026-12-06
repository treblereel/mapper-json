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

package org.treblereel.gwt.json.mapper.inner;

import com.google.gwt.junit.client.GWTTestCase;
import org.treblereel.gwt.json.mapper.annotation.JSONMapper;

public class InnerClassTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  private final InnerClassTest_Bean_JsonMapperImpl mapper =
      new InnerClassTest_Bean_JsonMapperImpl();

  public void test() {
    Bean tested = new Bean();
    assertEquals("{}", mapper.toJSON(tested));
    tested.setTestEnum(TestEnum.two);
    tested.setType("test");
    assertEquals("{\"testEnum\":\"two\",\"type\":\"test\"}", mapper.toJSON(tested));
  }

  @JSONMapper
  public static class Bean {

    private String type;

    private TestEnum testEnum;

    public String getType() {
      return type;
    }

    public void setType(String type) {
      this.type = type;
    }

    public TestEnum getTestEnum() {
      return testEnum;
    }

    public void setTestEnum(TestEnum testEnum) {
      this.testEnum = testEnum;
    }
  }

  public static enum TestEnum {
    one,
    two;
  }
}
