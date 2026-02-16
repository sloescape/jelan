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

/**
 *  <p>Package providing a set of classes for the inline construction of
 *  LL(1) language parsers.  Construction is inline in the sense that the
 *  parser can be described and immediately executed within the same java
 *  program.  This avoids the need for a separate generation phase that
 *  writes and compiles the parser program from the language specification.</p>     
 *  
 *  <p>The constructed parser analyses an input stream of tokens using a
 *  recursive descent approach and calls out to a client provided handler
 *  implementation as grammatical structures are parsed.  The parser is designed
 *  to be re-entrant so that it can be re-used many time within a program
 *  and can, with correct usage, be invoked simultaneously across many threads.</p>  
 * 
 *  <p>The parser is designed to give reasonably good performance, avoiding
 *  unnecessary object creation during analysis.  In an  informal test on my 
 *  1600 MHz Pentium M laptop, a 69 token simplified SQL select statement is
 *  analysed in about 100 microseconds (including token lexical analysis).</p>  
 *  
 *  <p>The following source code provides an example of parser definition 
 *  (and is the grammar used for the above mentioned performance test).
 *   
 *  <pre> 
 *  public Rule makeGrammar() {
 *      Rule tableName = save("tableName", IdentifierToken.RULE);
 *      Rule tableId = save("tableId", IdentifierToken.RULE);
 *      Rule columnOrTableName = save("columnOrTableName", IdentifierToken.RULE);
 *      Rule columnName = save("columnName", IdentifierToken.RULE);
 *      Rule value = save("value", choice(StringToken.RULE, NumberToken.RULE));
 *      
 *      Rule valueName = seq(
 *              save("tableIdentifier",IdentifierToken.RULE),
 *              DOT, columnName);
 *              
 *      Rule comparison = save("operator", tokenChoice(
 *              EQUALS,
 *              GREATER_THAN_OR_EQUALS,
 *              GREATER_THAN,
 *              LESS_THAN_OR_EQUALS,
 *              LESS_THAN,
 *              NOT_EQUALS,
 *              CONTAINS 
 *          ));
 *          
 *      Rule condition = call(CONDITION, seq(valueName, comparison, value));
 *      Seq expression = seq(); 
 *      Rule factor = call(FACTOR, 
 *              choice(seq(LPAREN, call(EXPRESSION, expression), RPAREN), condition));
 *      Rule term2 = call(TERM2, choice(factor, seq(save("negated",NOT), factor)));
 *      Rule term = call(TERM, seq(term2, repeat(seq(AND, term2))));
 *      expression.seq(term, repeat(seq(OR, term)));
 *      Rule columnSpec = call(COLUMN, seq(columnOrTableName,opt(seq(DOT, columnName)))); 
 *      Rule selectList = choice(DOT, seq(columnSpec,repeat(seq(COMMA, columnSpec))));
 *      Rule fromSpec = call(FROM_SPEC, seq(tableName, tableId));
 *      Rule fromList = seq(fromSpec, repeat(seq(COMMA, fromSpec)));
 *      
 *      return seq(SELECT, selectList, FROM, fromList, WHERE, call(EXPRESSION, expression), Tokens.END);
 *  }
 *  </pre>
 *  The example uses a number of helper methods static imported from
 *  the Parser class to keep the grammar definition as clean as possible and the 
 *  definition of the various constants is not shown.  The non-obvious 'note' and
 *  'watch' constructs indicate where signals should be sent to the parse Handler. 
 *  </p>
 *  
 *  <p>The followed code shows how to execute the above grammar:
 *  <pre>
 *      String text = "select person.name, person.age from personTable person where person.id = 123456";
 *      Parser parser = new Parser(new TokenStream(text, lexer), new MyHandler());
 *      parser.evaluate(grammar);
 *  </pre></p>
 *  
 *  <p>The parser has some limitations:</p>
 *  <ul>
 *    <li>The language grammar need to be LL(1)</li> 
 *    <li>The parser is not robust - if you give it incorrect input or use it in
 *        subversive ways it is likely to crash</li>
 *    <li>It does not detect badly specified recursion and may well fail with 
 *        stack overflows in these cases</li>
 *    <li>This is a strawman version.  It is quite possible that it will evolve
 *        substantially in future versions</li>
 *    <li>A very basic (and possibly duff) error recovery facility is provide.</li>
 *    <li>The parser is not currently well tested</li>
 *  </ul>
 */
package riverbed.jelan.parser.softparser;

