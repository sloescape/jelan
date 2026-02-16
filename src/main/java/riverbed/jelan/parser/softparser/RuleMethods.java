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
package riverbed.jelan.parser.softparser;

import riverbed.jelan.lexer.Token;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.RuleVisitor;

/** 
 * A helper class providing a set of static factory methods for constructing the
 * a parse graph intended for static import into client programs.  
 */
public class RuleMethods {
    
    /**
     * Create a Rule that matches one Rule from a given Rule list.
     *     
     * @param rules the Rule list to be matched 
     * @return the created ChoiceRule instance
     */
    public static ChoiceRule choice(Rule... rules) {
        return new ChoiceRule(rules);
    }
    
    /**
     * Create a named Rule that matches one Rule from a given Rule list.
     *     
     * @param name the name to assign to the created rule 
     * @param rules the Rule list to be matched 
     * @return the created ChoiceRule instance
     */
    public static ChoiceRule choice(String name, Rule... rules) {
        return new ChoiceRule(name, rules);
    }
    
    /**
     * Create a Rule that matches one Token from a Token list 
     *     
     * @param tokens the Token list to be matched 
     * @return the created TokenChoice instance
     */
    public static TokenChoiceRule tokenChoice(Token... tokens) {
        return new TokenChoiceRule(tokens);
    }
    
    /**
     * Create a named Rule that matches one Token from a Token list 
     *     
     * @param name the name to assign to the created rule 
     * @param tokens the Token list to be matched 
     * @return the created TokenChoice instance
     */
    public static TokenChoiceRule tokenChoice(String name, Token... tokens) {
        return new TokenChoiceRule(name, tokens);
    }
    
    /**
     * Create a Rule that marks a child Rule as optional.   
     *  
     * @param rule the child rule to be considered optional 
     * @return the created OptRule instance
     */
    public static OptRule opt(Rule rule) {
        return new OptRule(rule);
    }
    
    /**
     * Create a named Rule that marks a child Rule as optional.   
     *  
     * @param name the name to assign to the created rule 
     * @param rule the child rule to be considered optional 
     * @return the created OptRule instance
     */
    public static OptRule opt(String name, Rule rule) {
        return new OptRule(name, rule);
    }
    
    /**
     * Create a rule that repeatedly matches a child Rule until it stops
     * matching.   
     *  
     * @param rule the child rule to be repeatedly matched 
     * @return the created RepeatRule instance
     */
    public static RepeatRule repeat(Rule rule) {
        return new RepeatRule(rule);
    }
    
    /**
     * Create a named rule that repeatedly matches a child Rule until it stops
     * matching.   
     *  
     * @param name the name to assign to the created rule 
     * @param rule the child rule to be repeatedly matched 
     * @return the created RepeatRule instance
     */
    public static RepeatRule repeat(String name, Rule rule) {
        return new RepeatRule(name, rule);
    }
    
    /**
     * Create a rule that repeatedly matches a child Rule until it stops
     * matching with a required minimum number of matches.   
     *  
     * @param rule the child rule to be repeatedly matched 
     * @return the created RepeatRule instance
     */
    public static RepeatRule repeat(Rule rule, int repeatCount) {
        return new RepeatRule(rule,repeatCount);
    }
    
    /**
     * Create a rule that matches a child Rule optionally followed by a repeating separator rule 
     * and child rule sequence, for example a comma separated list 
     * matching with a required minimum number of matches.   
     *  
     * @param name the name to assign to the created rule 
     * @param rule the child rule to be repeatedly matched 
     * @return the created RepeatRule instance
     */
    public static Rule repeatList(Rule rule, Rule separator) {
        return new SeqRule(rule, repeat(seq(separator, rule)));
    }
    
    /**
     * Create a named rule that repeatedly matches a child Rule until it stops
     * matching with a required minimum number of matches.   
     *  
     * @param name the name to assign to the created rule 
     * @param rule the child rule to be repeatedly matched 
     * @return the created RepeatRule instance
     */
    public static RepeatRule repeat(String name, Rule rule, int repeatCount) {
        return new RepeatRule(name, rule,repeatCount);
    }
    
    /**
     * Create a rule that matches all of the rules in a given rule list in turn. 
     *  
     * @param rules the rule list to be matched 
     * @return the created SeqRule instance
     */
    public static SeqRule seq(Rule... rules) {
        return new SeqRule(rules);
    }
    
    /**
     * Create a named rule that matches all of the rules in a given rule list in turn. 
     *  
     * @param name the name to assign to the created rule 
     * @param rules the rule list to be matched 
     * @return the created SeqRule instance
     */
    public static SeqRule seq(String name, Rule... rules) {
        return new SeqRule(name, rules);
    }
    
    /**
     * Create a rule that saves the current token with the given name to a
     * ParseHandler instance if the child rule matches. 
     *  
     * @param name the name to assign to the saved token
     * @param rule the child rule to be matched 
     * @return the created SaveTokenRule instance
     */
    public static SaveTokenRule save(Object key, Rule rule) {
        return new SaveTokenRule(key, rule);
    }
    
    /**
     * Create a rule that calls out a ParseHandler instance to signal the start and
     * end of processing a child rule. 
     *  
     * @param marker a marker object passed to the ParseHandler  
     * @param rule the child rule to be matched 
     * @return the created CallRule instance
     */
    public static CallRule call(Object marker, Rule rule) {
        return new CallRule(marker, rule);
    }

    /**
     * Create a rule that calls out a ParseHandler instance to signal the start and
     * end of processing a child rule.  The CallRule will pass a null marker object
     * to the ParseHandler.
     *  
     * @param rule the child rule to be matched 
     * @return the created CallRule instance
     */
    public static CallRule call(Rule rule) {
        return new CallRule(null, rule);
    }

    public static final Rule END_RULE = new AbstractRule("<end>") {

        public Match matches(Parser parser) {
            return parser.stepToken(Token.END_TOKEN) ? Match.MATCHED : Match.UNMATCHED;
//            return parser.currentToken().equals(Token.END_TOKEN) ? Match.MATCHED : Match.UNMATCHED;
        }

        public Match require(Parser parser) {
            Match match = matches(parser); 
            if (match != Match.MATCHED)
                parser.error("jelan.parseError.endExpected", "End of input expected, scanning {0} at {1}");
            return match;
        }

        public void accept(RuleVisitor visitor) {
            visitor.visitEndRule(this);
        }

    };

    public static final Rule START_RULE = new AbstractRule("<start>") {

        public Match matches(Parser parser) {
            return parser.stepToken(Token.START_TOKEN) ? Match.MATCHED : Match.UNMATCHED;
        }

        public Match require(Parser parser) {
            Match match = matches(parser); 
            if (match != Match.MATCHED)
                parser.error("jelan.parseError.startExpected", "Start of input expected", this);
            return match;
        }
        
        public void accept(RuleVisitor visitor) {
            visitor.visitStartRule(this);
        }

    };

    /**
     * Create a rule that matches the start of input. 
     *  
     * @return the created EndRule instance
     */
    public static Rule start() {
        return START_RULE;
    }
    
    /**
     * Create a rule that matches the end of input. 
     *  
     * @return the created EndRule instance
     */
    public static Rule end() {
        return END_RULE;
    }
    
    /**
     * Create a rule that matches the class of the current token. 
     *  
     * @return the created TokenTypeRule instance
     */
    public static Rule tokenType(Class<? extends Token> theClass) {
        return new TokenTypeRule(theClass);
    }
    
    /**
     * Create a named rule that matches the class of the current token. 
     *  
     * @return the created TokenTypeRule instance
     */
    public static Rule tokenType(String name, Class<? extends Token> theClass) {
        return new TokenTypeRule(name, theClass);
    }

    /**
     * Create a rule to indicate that the syntax used is not implemented.
     * Any reference to the rule will result in an UnsupportedOoperationException. 
     *  
     * @return the created NotImplementedRule instance
     */
    public static Rule notImplemented(String text) {
        return new NotImplementedRule(text);
    }
    
}