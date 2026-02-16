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

package riverbed.jelan.parser.bnf;

import static riverbed.jelan.lexer.softlexer.LexMethods.aChar;
import static riverbed.jelan.lexer.softlexer.LexMethods.choice;
import static riverbed.jelan.lexer.softlexer.LexMethods.make;
import static riverbed.jelan.lexer.softlexer.LexMethods.mapChoice;
import static riverbed.jelan.lexer.softlexer.LexMethods.notChar;
import static riverbed.jelan.lexer.softlexer.LexMethods.opt;
import static riverbed.jelan.lexer.softlexer.LexMethods.repeat;
import static riverbed.jelan.lexer.softlexer.LexMethods.seq;
import static riverbed.jelan.lexer.softlexer.LexMethods.token;
import static riverbed.jelan.lexer.softlexer.LexMethods.unmatched;
import static riverbed.jelan.parser.softparser.RuleMethods.choice;
import static riverbed.jelan.parser.softparser.RuleMethods.end;
import static riverbed.jelan.parser.softparser.RuleMethods.opt;
import static riverbed.jelan.parser.softparser.RuleMethods.repeat;
import static riverbed.jelan.parser.softparser.RuleMethods.repeatList;
import static riverbed.jelan.parser.softparser.RuleMethods.seq;
import static riverbed.jelan.parser.softparser.RuleMethods.start;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.LineNumberReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.DebugCharSource;
import riverbed.jelan.lexer.DebugLexer;
import riverbed.jelan.lexer.Lexer;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.lexer.UnknownToken;
import riverbed.jelan.lexer.charset.CharSetFactory;
import riverbed.jelan.lexer.softlexer.CharSetLex;
import riverbed.jelan.lexer.softlexer.Lex;
import riverbed.jelan.lexer.softlexer.LexGrammar;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.ParseGrammar;
import riverbed.jelan.parser.softparser.SeqRule;
import riverbed.jelan.parser.softparser.SoftParser;
import riverbed.jelan.parser.softparser.TokenTypeRule;
import riverbed.jelan.parser.standardtokens.AbstractToken;
import riverbed.jelan.parser.standardtokens.SpecialToken;

/**
 * 
 */
public class BnfParser {
    
    private static final Logger log = LoggerFactory.getLogger(BnfParser.class);

    private static class BlankLine implements Token {

        private static final BlankLine singleton = new BlankLine();

        public static final TokenFactory FACTORY = new TokenFactory() {
            public Token makeToken(CharSource cs) {
                return singleton;
            }
            public String toString() {
                return "identifierTokenFactory";
            }
        };

        public String getText() {
            return "";
        }

        public boolean matches(Token token) {
            return this == token;
        }
        
        public static final Rule TYPE_RULE = new TokenTypeRule(BlankLine.class);
        
    }

    private static final AbstractToken 
        DEFINED_AS          = new SpecialToken("::="),
        OR                  = new SpecialToken("|"),
        REPEATING           = new SpecialToken("..."),
        LBRACE              = new SpecialToken("{"),
        RBRACE              = new SpecialToken("}"),
        LBRACKET            = new SpecialToken("["),
        RBRACKET            = new SpecialToken("]");
    
    
    private static ParseGrammar parseGrammar = loadGrammar();

    private static LexGrammar lexGrammar = loadLexGrammar();

    private static LexGrammar loadLexGrammar() {
        CharSetFactory csf = new CharSetFactory();
        CharSetLex whiteSpace = aChar(csf.createCharSet("whiteSpace").add(" \t\f\r"));
        
        Lex production = make(seq(aChar('<'), repeat(notChar('>')), aChar('>')), ProductionToken.FACTORY);
        Lex isDefinedAs = make(seq(aChar(':'),aChar(':'),aChar('=')),DEFINED_AS);
        Lex repeating = make(seq(aChar('.'),aChar('.'),aChar('.')),REPEATING);
        Lex token = token(make(mapChoice( 
                production,
                isDefinedAs,
                repeating,
                make(aChar('|'),OR),
                make(aChar('{'),LBRACE),
                make(aChar('}'),RBRACE), 
                make(aChar('['),LBRACKET),
                make(aChar('\n'),BlankLine.FACTORY),
                make(aChar(']'),RBRACKET)), SpecialToken.FACTORY));
        
        Lex whiteChars = repeat(whiteSpace);
        Lex comment1 = seq(aChar('-'),aChar('-'),repeat(notChar('\n')));
        Lex comment2 = seq(aChar('/'),aChar('*'),
                repeat(seq(2,repeat(notChar('*')),aChar('*'),unmatched(aChar('/')))));
        Lex singleLine = opt(seq(aChar('\n'),whiteChars));
        Lex ignored = repeat(choice(whiteChars, comment1, comment2, singleLine));
        return new LexGrammar(seq(ignored, token));
    }
    
    /**
     * @return
     */
    private static ParseGrammar loadGrammar() {

        SeqRule sequence = new SeqRule();
        Rule expression = repeatList(sequence, OR);
        Rule primary = choice (seq(LBRACE, expression, RBRACE),ProductionToken.TYPE_RULE, UnknownToken.TYPE_RULE);
        Rule factor = choice(seq(LBRACKET, primary, RBRACKET), primary);
        Rule term = seq(factor,opt(REPEATING));
        sequence.seq(term, repeat(term)); 
        Rule statement = seq(ProductionToken.TYPE_RULE, DEFINED_AS, expression);
        Rule statements = repeat(seq(repeat(BlankLine.TYPE_RULE), statement));
        Rule grammar = seq(start(), statements, end()); 
        return new ParseGrammar(grammar);
    }
    
    public static void main(String[] args) throws FileNotFoundException {
        if (args.length < 1)
            throw new IllegalArgumentException("Expected a file name");
        int start = 0;
        int length = args[0].length();
        if (length > 1 && (args[0].charAt(0) == '"' || args[0].charAt(0) == '\'')) {
            start = 1;
            length -= 1;
        }
        LineNumberReader in = new LineNumberReader(new FileReader(args[0].substring(start, length)));
//        CharSource cs = new LineReaderCharSource(in);
        CharSource cs = new DebugCharSource(new LineReaderCharSource(in));
        Lexer lexer = new DebugLexer(lexGrammar, cs);
        Parser parser = new SoftParser(parseGrammar, lexer, null);
        try {
            parser.parse();
        }
        catch (Exception e) {
            log.error("Exception thrown", e);
        }
    }

}
