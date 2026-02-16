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

import static riverbed.jelan.lexer.softlexer.LexMethods.*;
import static riverbed.jelan.parser.softparser.RuleMethods.*;

import riverbed.jelan.lexer.charset.CharSetFactory;
import riverbed.jelan.lexer.softlexer.CharSetLex;
import riverbed.jelan.lexer.softlexer.Lex;
import riverbed.jelan.lexer.softlexer.LexGrammar;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.ParseGrammar;
import riverbed.jelan.parser.softparser.SeqRule;
import riverbed.jelan.parser.standardtokens.AbstractToken;
import riverbed.jelan.parser.standardtokens.IdentifierToken;
import riverbed.jelan.parser.standardtokens.NumberToken;
import riverbed.jelan.parser.standardtokens.SpecialToken;
import riverbed.jelan.parser.standardtokens.StringToken;

public class SqlGrammar {

    public static final AbstractToken LPAREN = new SpecialToken("(");
    public static final AbstractToken RPAREN = new SpecialToken(")");
    public static final AbstractToken EQUALS = new SpecialToken("=");
    public static final AbstractToken COMMA = new SpecialToken(",");
    public static final AbstractToken ASTERISK = new SpecialToken("*");
    public static final AbstractToken DOT = new SpecialToken(".");
    public static final AbstractToken NOT_EQUALS = new SpecialToken("<>");
    public static final AbstractToken GREATER_THAN = new SpecialToken(">");
    public static final AbstractToken GREATER_THAN_OR_EQUALS = new SpecialToken(">=");
    public static final AbstractToken LESS_THAN = new SpecialToken("<");
    public static final AbstractToken LESS_THAN_OR_EQUALS = new SpecialToken("<=");
    public static final AbstractToken LIKE = new IdentifierToken("like");
    public static final AbstractToken NOT = new IdentifierToken("not");
    public static final AbstractToken SELECT = new IdentifierToken("select");
    public static final AbstractToken FROM = new IdentifierToken("from");
    public static final AbstractToken WHERE = new IdentifierToken("where");
    public static final AbstractToken AND = new IdentifierToken("and");
    public static final AbstractToken OR = new IdentifierToken("or");

    public static final String CONDITION = "Condition";
    public static final String FACTOR = "Factor";
    public static final String COLUMN = "Column";
    public static final String FROM_SPEC = "From spec";
    public static final String TERM = "Term";
    public static final String TERM2 = "Term2";
    public static final String EXPRESSION = "Expression";

    /**
     * identifier ::= ID_START_CHAR [ID_OTHER_CHAR]*
     * Number ::= Sign Unsigned | Unsigned
     * Sign ::= '+' | '-'
     * 
     * Unsigned ::= '0' ['.' [ DIGIT ]+  ]? 
     * 
     */
    public static LexGrammar makeSqlLexGrammar() {
        CharSetFactory csf = new CharSetFactory();
        CharSetLex whiteSpace = aChar(csf.createCharSet("whiteSpace").add(" \t\f\r\n"));
        CharSetLex nonZeroDigit = aChar(csf.createCharSet("nonZeroDigit").addRange('1','9'));
        CharSetLex digit = aChar(csf.createCharSet("digit").addRange('0','9'));
        CharSetLex idStartChar = aChar(csf.createCharSet("idStartChar").addRange('a','z').addRange('A','Z'));
        CharSetLex idOtherChar = aChar(csf.createCharSet("idOtherChar").addRange('a','z').addRange('A','Z').addRange('0','9').add('_'));
        CharSetLex sign = aChar(csf.createCharSet("sign").add('+').add('-'));
        CharSetLex escapes = aChar(csf.createCharSet("escapes").add('t').add('n').add('\\'));

        Lex identifier = make(seq(idStartChar, repeat(idOtherChar)), IdentifierToken.FACTORY);
        Lex optFraction  = opt(seq(aChar('.'),repeat(digit,1)));
        Lex integer = choice(aChar('0'),seq(nonZeroDigit,repeat(digit)));
        Lex number = make(seq(opt(sign),integer,optFraction),NumberToken.FACTORY);
        Lex stringChar = choice(seq(aChar('\\'), escapes), notChar('\''));
        Lex string = make(seq(aChar('\''),repeat(stringChar),aChar('\'')), StringToken.FACTORY);
        Lex makeNeq = make(aChar('>'), NOT_EQUALS); 
        Lex makeGeq = make(aChar('='), GREATER_THAN_OR_EQUALS); 
        Lex makeLeq = make(aChar('='), LESS_THAN_OR_EQUALS); 
        Lex lss = make(seq(aChar('<'),opt(choice(makeNeq, makeLeq))), LESS_THAN);
        Lex gtr = make(seq(aChar('>'),opt(makeGeq)), GREATER_THAN);

        Lex token = token(mapChoice( 
                identifier,
                number,
                string, 
                lss,
                gtr, 
                make(aChar('.'),DOT),
                make(aChar(','),COMMA),
                make(aChar('('),LPAREN),
                make(aChar(')'),RPAREN), 
                make(aChar('='),EQUALS),
                make(aChar('*'),ASTERISK)));
        
        return new LexGrammar(seq(repeat(whiteSpace), token));
      }
    
    /**
     * Create a Grammar for the following grammar:
     * <pre>
     *   Grammar ::= 'SELECT' SelectList 'FROM' FromList 'WHERE' Expression
     *   FromSpec ::= TableName TableIdentifier
     *   SelectList ::= * | ColumnSpec [ ',' ColumnSpec ]*
     *   ColumnSpec = ColumnOrTableName [ '.' ColumnName ] 
     *   Expression ::= Term [ 'OR' Term ]*
     *   Term ::= Term2 [ 'AND' Term2 ]*
     *   Term2 ::= 'NOT' Factor | Factor
     *   Factor ::= '(' Expression ')' | Condition
     *   Condition ::= ValueName Comparison Value
     *   ValueName ::= TableIdentifier '.' ColumnName
     *   Comparison ::= '=' | '>=' | '<=' | '>' | '<' | '<>' | 'contains'
     *   Value ::= string | number
     * </pre>
     * The grammar is constructed to be LL(1) so that it can be easily parsed 
     * using a recursive descent approach.  
     */   
    public static ParseGrammar makeSqlGrammar() {
        Rule tableName = save("tableName", IdentifierToken.TYPE_RULE);
        Rule tableId = save("tableId", IdentifierToken.TYPE_RULE);
        Rule columnOrTableName = save("columnOrTableName", IdentifierToken.TYPE_RULE);
        Rule columnName = save("columnName", IdentifierToken.TYPE_RULE);
        Rule value = save("value", choice(StringToken.TYPE_RULE, NumberToken.TYPE_RULE));
        Rule valueName = seq(
                save("tableIdentifier",IdentifierToken.TYPE_RULE),
                DOT, columnName);
        Rule comparison = save("operator", tokenChoice(
                EQUALS,
                GREATER_THAN_OR_EQUALS,
                GREATER_THAN,
                LESS_THAN_OR_EQUALS,
                LESS_THAN,
                NOT_EQUALS,
                LIKE 
            ));
        Rule condition = call(CONDITION, seq(valueName, comparison, value));
        SeqRule expression = new SeqRule("expression"); // deferred specification
        Rule factor = call(FACTOR, 
                choice(seq(LPAREN, call(EXPRESSION, expression), RPAREN), condition));
        Rule term2 = call(TERM2, choice(factor, seq(save("negated",NOT), factor)));
        Rule term = call(TERM, seq(term2, repeat(seq(AND, term2))));
        expression.seq(term, repeat(seq(OR, term)));
        Rule columnSpec = call(COLUMN, seq(columnOrTableName,opt("column name", seq(DOT, columnName)))); 
        Rule selectList = seq(columnSpec, repeat(seq(COMMA, columnSpec)));
        Rule fromSpec = call(FROM_SPEC, seq(tableName, tableId));
        Rule fromList = seq(fromSpec, repeat(seq(COMMA, fromSpec)));
        ParseGrammar grammar = new ParseGrammar(seq(start(), SELECT, selectList, FROM, fromList, WHERE, call(EXPRESSION, expression), end()));
        grammar.check();
        return grammar;
    }

    public static ParseGrammar makeSqlNamedGrammar() {
        Rule tableName = save("tableName", IdentifierToken.TYPE_RULE);
        Rule tableId = save("tableId", IdentifierToken.TYPE_RULE);
        Rule columnOrTableName = save("columnOrTableName", IdentifierToken.TYPE_RULE);
        Rule columnName = save("columnName", IdentifierToken.TYPE_RULE);
        Rule value = save("value", choice(StringToken.TYPE_RULE, NumberToken.TYPE_RULE));
        Rule valueName = seq(
                save("tableIdentifier",IdentifierToken.TYPE_RULE),
                DOT, columnName);
        Rule comparison = save("operator", tokenChoice("comparison",
                EQUALS,
                GREATER_THAN_OR_EQUALS,
                GREATER_THAN,
                LESS_THAN_OR_EQUALS,
                LESS_THAN,
                NOT_EQUALS,
                LIKE 
            ));
        Rule condition = call(CONDITION, seq("condition", valueName, comparison, value));
        SeqRule expression = new SeqRule("expression"); // deferred specification
        Rule factor = call(FACTOR, 
                choice("factor",seq(LPAREN, call(EXPRESSION, expression), RPAREN), condition));
        Rule term2 = call(TERM2, choice("term2",factor, seq(save("negated",NOT), factor)));
        Rule term = call(TERM, seq("term",term2, repeat(seq(AND, term2))));
        expression.seq(term, repeat("or term",seq(OR, term)));
        Rule columnSpec = call(COLUMN, seq("columnSpec", columnOrTableName,opt(seq(DOT, columnName)))); 
        Rule selectList = seq("selectList",columnSpec, repeat(seq(COMMA, columnSpec)));
        Rule fromSpec = call(FROM_SPEC, seq(tableName, tableId));
        Rule fromList = seq("fromSpec", fromSpec, repeat(seq(COMMA, fromSpec)));
        return new ParseGrammar(seq("statement",SELECT, selectList, FROM, fromList, WHERE, call(EXPRESSION, expression), end()));
    }

}
