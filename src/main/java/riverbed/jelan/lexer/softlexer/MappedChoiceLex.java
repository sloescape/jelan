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

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.CharacterVisitor;
import riverbed.jelan.lexer.LexException;
import riverbed.jelan.lexer.Lexer;


/**
 * An optimisation of the Choice lex that selects one from a list of lexes. The
 * optimisation trades memory for speed by using an array/map of the initial
 * characters associated with the child lexes.
 * 
 * The accept and mayBeEmpty methods in Lex are needed to support this
 * optimisation. Note that the optimisation is limited by the need to
 * preserve Lex instances in the graph.  This results in unnecessary
 * comparisons being executed that could be avoided using a better approach.
 */
public class MappedChoiceLex implements Lex {
    
    Map<Character, Lex> charLexMap = new HashMap<Character, Lex>();
    Lex[] charLexs = new Lex[256];

    private void set(char character, Lex term) {
        if (character < charLexs.length)
            charLexs[character] = term;
        else
            charLexMap.put(Character.valueOf(character), term);
    }

    private Lex get(char character) {
        if (character < charLexs.length)
            return charLexs[character];
        return (Lex) charLexMap.get(Character.valueOf(character));
    }

    public MappedChoiceLex(Lex... lexes) {
        if (lexes == null || lexes.length < 1)
            throw new RuntimeException("At least one lex required");
        CharVisitor visitor = new CharVisitor();

        for (Lex lex : lexes) {
            visitor.setLex(lex);
            lex.accept(visitor);
        }
    }

    public Match matches(Lexer lexer) {
        CharSource cs = lexer.charSource();
        if (!cs.finished()) {
            Lex lex = get(cs.getChar());
            if (lex != null)
                return lex.matches(lexer);
        }
        return Match.UNMATCHED;
    }

    public void accept(CharacterVisitor visitor) {
        for (char ch = 0; ch < charLexs.length; ch++) {
            if (charLexs[ch] != null)
                visitor.visit(ch);
        }
        for (Character ch : charLexMap.keySet()) {
            visitor.visit(ch.charValue());
        }
    }

    public boolean mayBeEmpty() {
        for (char ch = 0; ch < charLexs.length; ch++) {
            if (charLexs[ch] != null && charLexs[ch].mayBeEmpty())
                return true;
        }
        for (Entry<Character, Lex> e : charLexMap.entrySet()) {
            if (e.getValue().mayBeEmpty())
                return true;
        }
        return false;
    }

    /* (non-Javadoc)
     * @see riverbed.jelan.lexer.softlexer.Lex#accept(riverbed.jelan.lexer.softlexer.LexVisitor)
     */
    public void accept(riverbed.jelan.lexer.softlexer.LexVisitor visitor) {
        visitor.visitMappedChoiceLex(this);
    }

    private class CharVisitor implements LexVisitor, CharacterVisitor {
        private Lex currentLex;

        public void setLex(Lex lex) {
            currentLex = lex;
        }

        public void visit(char character) {
            if (get(character) != null)
                throw new LexException("Duplicate character in ChooseLex: '" + character + "'");
            set(character, currentLex);
        }

        public void visitCharSetLex(CharSetLex charSetLex) {
            charSetLex.getCharSet().receive(this);
            
        }

        public void visitChoiceLex(ChoiceLex choiceLex) {
            int count = choiceLex.getLexCount();
            for (int i = 0; i < count; i++)
                choiceLex.getChildLex(i).accept(this);
        }

        public void visitMakeLex(MakeLex makeLex) {
            makeLex.getChildLex().accept(this);
        }

        public void visitMappedChoiceLex(MappedChoiceLex mappedChoiceLex) {
            Map<Character, Lex> map = mappedChoiceLex.getChildMap();
            for (Character c : map.keySet()) {
                set(c, mappedChoiceLex);
            }
        }

        public void visitNotCharSetLex(NotCharSetLex notCharSetLex) {
            throw new RuntimeException("NotCharSetLex not supported by Mapped Choice");
        }

        public void visitOptLex(OptLex optLex) {
            optLex.getChildLex().accept(this);
        }

        public void visitRepeatLex(RepeatLex repeatLex) {
            repeatLex.getChildLex().accept(this);
        }

        public void visitSeqLex(SeqLex seqLex) {
            int i = 0;
            boolean finished = false;
            while (!finished && i < seqLex.getLexCount()) {
                Lex child = seqLex.getChildLex(i);
                child.accept(this);
                finished = !child.mayBeEmpty();
                i++;
            }
        }

        public void visitTokenLex(TokenLex tokenLex) {
            tokenLex.getChildLex().accept(this);
        }

        public void visitUnmatchedLex(UnmatchedLex unmatchedLex) {
            throw new RuntimeException("UnmatchedLex not supported by Mapped Choice");
        }
    }

    public Map<Character, Lex> getChildMap() {
        return Collections.unmodifiableMap(charLexMap);
    }
}
