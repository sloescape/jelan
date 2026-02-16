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

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.DebugLexer;
import riverbed.jelan.lexer.Lexer;
import riverbed.jelan.lexer.StringCharSource;
import riverbed.jelan.lexer.softlexer.LexGrammar;
import riverbed.jelan.parser.ParseException;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.softparser.DebugParser;
import riverbed.jelan.parser.softparser.ParseGrammar;

public class HqlTest extends AbstractTests {
    
    
    private  static final ParseGrammar grammar = HqlGrammar.getGrammar();
    private static final LexGrammar lexGrammar = HqlGrammar.getLexGrammar();
    private DebugHandler myHandler = new DebugHandler(); 

    private void hql(String text) {
        CharSource cs = new StringCharSource(text);
        Lexer lexer = new DebugLexer(lexGrammar, cs);
        Parser parser = new DebugParser(grammar, lexer, myHandler);
        parser.parse();
    }
    
	@Test
    public void testFrom1() {
        hql("from eg.Cat");
    }

	@Test
    public void testFrom2() {
        hql("from Cat");
    }

	@Test
    public void testAlias() {
        hql("from Cat as cat");
    }

	@Test
    public void testAliasShort() {
        hql("from Cat cat");
    }

	@Test
    public void testFromList() {
        hql("from Formula, Parameter");
    }

	@Test
    public void testAliasList() {
        hql("from Formula as form, Parameter as param");
    }

	@Test
    public void testJoins1() {
        hql("from Cat as cat inner join cat.mate as mate left outer join cat.kittens as kitten");
    }

	@Test
    public void testJoins2() {
        hql("from Cat as cat left join cat.mate.kittens as kittens");
    }

	@Test
    public void testFullJoin() {
        hql("from Formula form full join form.parameter param");
    }

	@Test
    public void testJoins3() {
        hql("from Cat as cat join cat.mate as mate left join cat.kittens as kitten");
    }

	@Test
    public void testWith() {
        hql("from Cat as cat left join cat.kittens as kitten with kitten.bodyWeight > 10.0");
    }

	@Test
    public void testJoins4() {
        hql("from Cat as cat inner join fetch cat.mate left join fetch cat.kittens");
    }

	@Test
    public void testMultiJoins() {
        hql("from Cat as cat inner join fetch cat.mate left join fetch cat.kittens child left join fetch child.kittens");
    }

	@Test
    public void testFetchAll() {
        hql("from Document fetch all properties order by name");
    }

	@Test
    public void testFetchAllFunctions() {
        hql("from Document doc fetch all properties where lower(doc.name) like '%cats%'");
    }

	@Test
    public void testLike() {
        hql("from Cat as cat where cat.mate.name like '%s%'");
    }

	@Test
    public void testSelect1() {
        hql("select mate from Cat as cat inner join cat.mate as mate");
    }

	@Test
    public void testSelectList() {
        hql("select mother, offspr, mate.name from DomesticCat as mother inner join mother.mate as mate left outer join mother.kittens "
        		+ "as offspr");
    }

	@Test
    public void testSelectFunctions() {
        hql("select max(bodyWeight) as max, min(bodyWeight) as min, count(*) as n from Cat cat");
    }

	@Test
    public void testMaths() {
        hql("select cat.weight + sum(kitten.weight) from Cat cat join cat.kittens kitten group by cat.id, cat.weight");
    }
    
	@Test
    public void testHex() {
        hql("select cat.weight from Cat cat where cat.id > 0x123FFf");
    }
    
	@Test
    public void testOctal() {
        hql("select cat.weight from Cat cat where cat.paws >= 077654321");
    }
    
	@Test
    public void testErr1() {
        try {
            hql("from");
            fail("ParseException expected");
        }
        catch(ParseException e) {
            assertEquals("fromRange expected, scanning <end> at 4", e.getMessage());
        }
    }

	@Test
    public void testErr2() {
        try {
            hql("select cat.weight from Cat cat where cat.id > 0x12fg");
            fail("ParseException expected");
        }
        catch(ParseException e) {
            assertEquals("End of input expected, scanning identifier('g') at 51", e.getMessage());
        }
    }
    
	@Test
    public void testErr3() {
        try {
            hql("select cat.weight from Cat cat where cat.paws >= 07765832");
            fail("ParseException expected");
        }
        catch(ParseException e) {
            assertEquals("End of input expected, scanning integer(832) at 54", e.getMessage());
        }
    }
    
}
