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

import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.lexer.charset.CharSet;
import riverbed.jelan.lexer.charset.SingleCharSet;

/**
 * A helper class providing a set of static factory methods for constructing the
 * a Lex graph intended for static import into client programs.  
 */
public class LexMethods {

    /**
     * Create a Lex that matches one Lex from a given lex list.    
     * @param lexes the Lex list to be matched 
     * @return the created ChoiceLex instance
     */
    public static ChoiceLex choice(Lex... lexes) {
        return new ChoiceLex(lexes);
    }
    
    /**
     * Create a Lex that matches one Lex from a given lex list optimised 
     * using a map in place of sequential rule execution.    
     *  
     * @param lexes the Lex list to be matched 
     * @return the created MappedChoiceLex instance
     */
    public static MappedChoiceLex mapChoice(Lex... lexes) {
        return new MappedChoiceLex(lexes);
    }
    
    /**
     * Create a Lex that marks a child Lex as optional.   
     *  
     * @param lex the child lex to be considered optional 
     * @return the created OptLex instance
     */
    public static OptLex opt(Lex lex) {
        return new OptLex(lex);
    }
    
    /**
     * Create a Lex that repeatedly matches a child Lex until it stops matching.   
     *  
     * @param lex the child lex to be repeatedly matched 
     * @return the created RepeatLex instance
     */
    public static RepeatLex repeat(Lex lex) {
        return new RepeatLex(lex);
    }
    
    /**
     * Create a Lex that repeatedly matches a child Lex until it stops
     * matching and requires a minimum number of matches.  Match.FAILED is
     * returned if the rule was matched at least 
     *  
     * @param lex the child lex to be repeatedly matched 
     * @return the created RepeatLex instance
     */
    public static RepeatLex repeat(Lex lex, int requiredCount) {
        return new RepeatLex(lex, requiredCount);
    }
    
    /**
     * Create a Lex that matches all of the Lexes in a given lex list in turn. 
     *  
     * @param lexes the Lex list to be matched 
     * @return the created SeqLex instance
     */
    public static SeqLex seq(Lex... lexes) {
        return new SeqLex(lexes);
    }
    
    /**
     * Create a Lex that matches all of the Lexes in a given lex list in turn.
     * If an unmatched lex is encountered and at least requiredCount lexes have matched    
     * then unmatched is returned otherwise failed is returned. 
     * @param lexes the Lex list to be matched 
     * @return the created SeqLex instance
     */
    public static SeqLex seq(int requiredCount, Lex... lexes) {
        return new SeqLex(requiredCount, lexes);
    }
    
    /**
     * Create a Lex that matches a character in a character set.
     *  
     * @param charSet set of characters to match against. 
     * @return the created CharSetLex instance
     */
    public static CharSetLex aChar(CharSet charSet) {
        return new CharSetLex(charSet);
    }
    
    /**
     * Create a Lex that matches a specific character.
     *  
     * @param ch character to match against. 
     * @return the created CharSetLex instance
     */
    public static CharSetLex aChar(char ch) {
        return new CharSetLex(ch);
    }
    
    
    /**
     * Create a Lex that will manufacture a token if a child rule matches.
     *  
     * @param lex the child rule to be applied 
     * @param factory the factory to manufacture a token 
     * @return the created MakeLex instance
     */
    public static MakeLex make(Lex lex, TokenFactory factory) {
        return new MakeLex(lex, factory);
    }

    /**
     * Create a Lex that matches when a character is not a specific character.
     *  
     * @param ch character to match against. 
     * @return the created NotCharSetLex instance
     */
    public static NotCharSetLex notChar(char ch) {
        return new NotCharSetLex(new SingleCharSet(ch));
    }
    
    /**
     * Create a Lex that matches when a character does not belong to a 
     * given character set.
     *  
     * @param charSet set of characters to match against. 
     * @return the created NotCharSetLex instance
     */
    public static NotCharSetLex notChar(CharSet charSet) {
        return new NotCharSetLex(charSet);
    }
    
    /**
     * Create a Lex that matches when a character is not a specific character.
     *  
     * @param ch character to match against. 
     * @return the created NotCharSetLex instance
     */
    public static UnmatchedLex unmatched(Lex lex) {
        return new UnmatchedLex(lex);
    }
    
    /**
     * Create a Lex that initiates the saving of characters in the CharSource.
     * A token lex is required in the Lex graph somewhere above any MakeLex.  
     * Typically there is only a single token lex in a Lex graph.
     *  
     * @param lex the Lex graph containing MakeLex rules. 
     * @return the created TokenLex instance
     */
    public static TokenLex token(Lex lex) {
        return new TokenLex(lex);
    }
}
