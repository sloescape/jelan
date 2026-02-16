/* 
 *  Java Embedded Language Analyzer(JELAN)
 *
 *  Copyright (C) 2008 Steve Potter (steve@riverbed.demon.co.uk)
 *
 *  This file is part of the Java Embedded Language Analyzer(JELAN).
 *
 *  JELAN is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License as
 *  published by the Free Software Foundation, either version 3 of
 *  the License, or (at your option) any later version.
 *
 *  JELAN is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public
 *  License along with JELAN.  If not, see <http://www.gnu.org/licenses/>.
 */
package riverbed.jelan.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ExpressionTest extends AbstractTests {

	@Test
    public void testSimple() {
        String result = ExpressionEvaluator.evaluate("1");
        assertEquals("1", result);
    }

	@Test
    public void testAdd() {
        String result = ExpressionEvaluator.evaluate("1+2");
        assertEquals("3", result);
    }

	@Test
    public void testAdd1() {
        String result = ExpressionEvaluator.evaluate("1+2+3+4+5");
        assertEquals("15", result);
    }

	@Test
    public void testMult() {
        String result = ExpressionEvaluator.evaluate("10*11");
        assertEquals("110", result);
    }

	@Test
    public void testAssoc1() {
        String result = ExpressionEvaluator.evaluate("7+8*9");
        assertEquals("79", result);
    }

	@Test
    public void testAssoc2() {
        String result = ExpressionEvaluator.evaluate("9*8+7");
        assertEquals("79", result);
    }

	@Test
    public void testNeg1() {
        String result = ExpressionEvaluator.evaluate("-1000");
        assertEquals("-1000", result);
    }

	@Test
    public void testNeg2() {
        String result = ExpressionEvaluator.evaluate("-678 + 78 ");
        assertEquals("-600", result);
    }

	@Test
    public void testNeg3() {
        String result = ExpressionEvaluator.evaluate("100 + -50 ");
        assertEquals("50", result);
    }

	@Test
    public void testExp1() {
        String result = ExpressionEvaluator.evaluate("3e3 + 5");
        assertEquals("3005", result);
    }

	@Test
    public void testExp2() {
        String result = ExpressionEvaluator.evaluate("0.1e-2 + 0.003");
        assertEquals("0.004", result);
    }

	@Test
    public void testFraction1() {
        String result = ExpressionEvaluator.evaluate("1.");
        assertEquals("1", result);
    }

	@Test
    public void testFraction2() {
        String result = ExpressionEvaluator.evaluate(".005");
        assertEquals("0.005", result);
    }

	@Test
    public void testFraction3() {
        String result = ExpressionEvaluator.evaluate("-.08 + .03");
        assertEquals("-0.05", result);
    }

	@Test
    public void testMax1() {
        String result = ExpressionEvaluator.evaluate("max(1,2)");
        assertEquals("2", result);
    }

	@Test
    public void testMax2() {
        String result = ExpressionEvaluator.evaluate("max(10,9.999)");
        assertEquals("10", result);
    }

	@Test
    public void testMin1() {
        String result = ExpressionEvaluator.evaluate("min(1,2)");
        assertEquals("1", result);
    }

	@Test
    public void testMin2() {
        String result = ExpressionEvaluator.evaluate("min(10,9.999)");
        assertEquals("9.999", result);
    }

	@Test
    public void testMin3() {
        String result = ExpressionEvaluator.evaluate("min(2*5,min(3*3,4*2))");
        assertEquals("8", result);
    }

	@Test
    public void testMod1() {
        String result = ExpressionEvaluator.evaluate("5 % 3");
        assertEquals("2", result);
    }

	@Test
    public void testErr1() {
        String result = ExpressionEvaluator.evaluate(". + 1");
        assertTrue(result.startsWith("Parse Error:"));
    }
}
