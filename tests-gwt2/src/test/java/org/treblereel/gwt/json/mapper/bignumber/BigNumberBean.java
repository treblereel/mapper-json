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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import org.treblereel.gwt.json.mapper.annotation.JSONMapper;

@JSONMapper
public class BigNumberBean {

  private BigDecimal decimal;
  private BigInteger integer;
  private BigDecimal[] decimals;
  private List<BigInteger> integers;

  public BigDecimal getDecimal() {
    return decimal;
  }

  public void setDecimal(BigDecimal decimal) {
    this.decimal = decimal;
  }

  public BigInteger getInteger() {
    return integer;
  }

  public void setInteger(BigInteger integer) {
    this.integer = integer;
  }

  public BigDecimal[] getDecimals() {
    return decimals;
  }

  public void setDecimals(BigDecimal[] decimals) {
    this.decimals = decimals;
  }

  public List<BigInteger> getIntegers() {
    return integers;
  }

  public void setIntegers(List<BigInteger> integers) {
    this.integers = integers;
  }
}
