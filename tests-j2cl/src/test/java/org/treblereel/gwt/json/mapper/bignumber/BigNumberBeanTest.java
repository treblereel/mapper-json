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
package org.treblereel.gwt.json.mapper.bignumber;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.j2cl.junit.apt.J2clTestInput;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import org.junit.Test;

@J2clTestInput(BigNumberBeanTest.class)
public class BigNumberBeanTest {

  // browsers parse JSON numbers as doubles, so the values must be exactly representable
  private final BigNumberBean_JsonMapperImpl mapper = BigNumberBean_JsonMapperImpl.INSTANCE;

  @Test
  public void testSerialize() {
    BigNumberBean bean = new BigNumberBean();
    bean.setDecimal(new BigDecimal("1234.5678"));
    bean.setInteger(new BigInteger("9007199254740991"));
    bean.setDecimals(new BigDecimal[] {new BigDecimal("1.5"), new BigDecimal("2.25")});
    bean.setIntegers(Arrays.asList(BigInteger.ONE, BigInteger.TEN));

    assertEquals(
        "{\"decimal\":1234.5678,"
            + "\"decimals\":[1.5,2.25],"
            + "\"integer\":9007199254740991,"
            + "\"integers\":[1,10]}",
        mapper.toJSON(bean));
  }

  @Test
  public void testRoundTrip() {
    BigNumberBean bean = new BigNumberBean();
    bean.setDecimal(new BigDecimal("1234.5678"));
    bean.setInteger(new BigInteger("9007199254740991"));
    bean.setDecimals(new BigDecimal[] {new BigDecimal("1.5"), new BigDecimal("2.25")});
    bean.setIntegers(Arrays.asList(BigInteger.ONE, BigInteger.TEN));

    BigNumberBean result = mapper.fromJSON(mapper.toJSON(bean));
    assertEquals(bean.getDecimal(), result.getDecimal());
    assertEquals(bean.getInteger(), result.getInteger());
    assertArrayEquals(bean.getDecimals(), result.getDecimals());
    assertEquals(bean.getIntegers(), result.getIntegers());
  }

  @Test
  public void testNulls() {
    assertEquals("{}", mapper.toJSON(new BigNumberBean()));
    BigNumberBean result = mapper.fromJSON("{}");
    assertNull(result.getDecimal());
    assertNull(result.getInteger());
    assertNull(result.getDecimals());
    assertNull(result.getIntegers());
  }
}
