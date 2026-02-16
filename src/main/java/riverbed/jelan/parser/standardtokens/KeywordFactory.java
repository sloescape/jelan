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
package riverbed.jelan.parser.standardtokens;

import java.util.HashMap;
import java.util.Map;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.lexer.UnknownToken;

public class KeywordFactory implements TokenFactory {
    
    private Map<String, Token> keywordMap = new HashMap<String, Token>();
    
    private TokenFactory defaultFactory;

    public static TokenFactory factory(TokenFactory defaultFactory, Token... tokens) {
        return new KeywordFactory(defaultFactory, tokens);
    }
    
    public static TokenFactory keywordOrIdentifier(Token... tokens) {
        return new KeywordFactory(IdentifierToken.FACTORY, tokens);
    }
    
    public static TokenFactory keywordOrUnknown(Token... tokens) {
        return new KeywordFactory(UnknownToken.FACTORY, tokens);
    }
    
    private KeywordFactory(TokenFactory defaultFactory, Token... tokens) {
        for (Token token : tokens)
            keywordMap.put(token.getText(), token);
        this.defaultFactory = defaultFactory;
    }
    
    public Token makeToken(CharSource cs) {
        String text = cs.getSaved(); 
        Token t = keywordMap.get(text);
        return t != null ? t : defaultFactory.makeToken(cs);
    }
    
    public String toString() {
        return "keyword factory";
    }
}
