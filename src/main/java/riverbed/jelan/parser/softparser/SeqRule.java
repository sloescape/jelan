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

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;

import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.RuleVisitor;

/**
 * A parsing rule that requires a sequence of child rules to match.
 * In a sequence, an empty indication is considered an acceptible
 * match.  If all the elements of the sequence are empty, an empty 
 * is returned  
 */
public class SeqRule extends AbstractRule {

    /** Destination for all log output */
//    private static final Logger log = Logger.getLogger(Seq.class);
    
    private Rule[] rules;

    /**
     * Constructor for deferred specification 
     */
    public SeqRule(String name) {
        super(name);
    }
    
    public SeqRule() {
        super("sequence");
    }
    
    public SeqRule(String name, Rule... rules) {
        super(name);
        if (rules == null || rules.length < 1)
            throw new RuntimeException("At least one rule required");
        this.rules = rules; 
    }

    public SeqRule(Rule... rules) {
        this("sequence", rules);
    }

    public void seq(Rule... rules) {
        if (rules == null || rules.length < 1)
            throw new RuntimeException("At least one rule required");
        if (this.rules != null)
            throw new RuntimeException("Sequence rule already specified");
        this.rules = rules;
    }

    public Match matches(Parser parser) {
        for (int i=0; i < rules.length; i++) {
            Match match = matchRule(parser, rules[i]);
            switch (match) {
                case UNMATCHED:
                case FAILED:
                    return match;
                    
                case MATCHED:
                    for (++i; i < rules.length; i++)
                        requireRule(parser, rules[i]);
                    return Match.MATCHED;
                default:
                    break;
            }
        }
        return Match.EMPTY;
    }

    public Match require(Parser parser) {
        Match match = matches(parser);
        if (match != Match.MATCHED)
            parser.error("jelan.parseError.unmatchedSequence", "unexpected token in {2}, scanning {0} at {1}", this);
        return match;
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitSeqRule(this);
    }

    public Iterator<Rule> getChildRules() {
        return Collections.unmodifiableList(Arrays.asList(rules)).iterator();
    }

    public Rule getChildRule(int index) {
        return rules[index];
    }
    
    public int getRuleCount() {
        return rules.length;
    }

}
