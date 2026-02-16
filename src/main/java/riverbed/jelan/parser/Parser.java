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
package riverbed.jelan.parser;

import riverbed.jelan.lexer.Token;

/**
 * A Parser employs a set of grammar rules to analyse a stream of tokens.  
 * It provides methods to manipulate the token stream for use during analysis
 * and methods to receive information captured during analysis typically
 * forwarded to the client. 
 */
public interface Parser {

    /**
     * Retrieve the current token being examined.
     * 
     * @return the current token
     */
    Token currentToken();

    /**
     * Analyse and return the next token.
     * 
     * @return the Token analysed
     */
    Token nextToken();

    /**
     * If the given token matches the current token in the token stream 
     * retrieve the next token. If it does not match, the current token
     * remains.  
     * 
     * @param token token to be matched
     * @return true if the token matched otherwise false
     */
    boolean stepToken(Token token);

    /**
     * Returns true if the current token is of a specified class. Unlike matches, 
     * this does not step to the next token.
     * 
     * @return true if the current token is of a specified class otherwise false.
     */
    boolean matchesClass(Class<? extends Token> clazz);

    /**
     * Verify that the current token matches a specified token.  A failure to match
     * a is typically reported as an error to the Parser.
     * 
     * @param token the token expected
     */
    void require(Token token);

    void error(String messageCode, String defaultMessage, Object... parameters);
        
    Rule.Match matchRule(Rule rule);

    Rule.Match requireRule(Rule rule);
    
    void parse();
    
    Object getHandler();

    /**
     * @return
     */
    int currentLocation();
}
