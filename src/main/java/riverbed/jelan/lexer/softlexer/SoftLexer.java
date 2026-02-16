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
package riverbed.jelan.lexer.softlexer;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.LexException;
import riverbed.jelan.lexer.StringCharSource;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.UnknownToken;

/**
 * An implementation of Lexer that employs a supplied Lex tree to
 * identify the tokens in a character source.
 * A new Lexer is created for each stream of characters to be 
 * analysed but the Lex tree can be re-used. 
 */
public class SoftLexer implements riverbed.jelan.lexer.Lexer {

    private static final boolean consumptionCheck = false;

    private LexGrammar grammar;
    private CharSource charSource;
    private Token currentToken = Token.START_TOKEN;
    private int tokenStart;

    public SoftLexer(LexGrammar grammar, String text) {
        this(grammar, new StringCharSource(text));
    }
    
    public SoftLexer(LexGrammar grammar, CharSource charSource) {
        this.grammar = grammar;
        this.charSource = charSource;
    }
    
    public Token nextToken() {
        if (charSource.finished()) {
            charSource.startSaving();
            charSource.stopSaving();
            setToken(Token.END_TOKEN);
        }
        else {
            currentToken = null;
            if (consumptionCheck) {
              int location = charSource.currentLocation();
              grammar.matches(this);
              if (location == charSource.currentLocation() )
                  throw new LexException("Nothing consumed");
            }
            else
                grammar.matches(this);
            
            if (currentToken == null) {
            
                // No token found.  If any characters are saved, return them as
                // an unknown token, otherwise if the end of input has been reached
                // return the end token, otherwise return the current character as an
                // unknown token
                
                if (!charSource.isSaving())
                    charSource.startSaving();
                    
                if (charSource.hasSaved())
                    setToken(UnknownToken.FACTORY.makeToken(charSource));
                else if (charSource.finished())
                    setToken(Token.END_TOKEN);
                else {
                    charSource.consume();
                    setToken(UnknownToken.FACTORY.makeToken(charSource));
                }
                charSource.stopSaving();
            }
        }
        
        return currentToken;
    }

    public CharSource charSource() {
        return charSource;
    }

    public Token currentToken() {
        return currentToken;
    }

    public void setToken(Token token) {
        this.currentToken = token; 
        this.tokenStart = charSource.startLocation();
    }

    public int currentLocation() {
        return tokenStart;
    }

    public boolean stepToken(Token token) {
        if (token.matches(currentToken)) {
            nextToken();
            return true;
        }
        return false;
    }

    /**
     * Returns true if the current token is of a specified class.
     * 
     * @return true if the current token is of a specified class otherwise false.
     */
    public boolean matchesClass(Class<? extends Token> clazz) {
        Class<? extends Token> currentClass = currentToken.getClass();
//        return currentClass.equals(clazz);
        return clazz.isAssignableFrom(currentClass);
    }
    
    public void error(String text) {
        // Currently do nothing - should result in an unknown token
    }
}
