/*
 * Copyright © 2026 IKE Network (support@ike.network)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package network.ike.foundation.ike.terms;

import dev.ikm.tinkar.common.id.PublicId;
import dev.ikm.tinkar.common.id.PublicIds;
import dev.ikm.tinkar.entity.builder.ActiveStamp;
import dev.ikm.tinkar.entity.builder.KnowledgeSet;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.EntityProxy;
import dev.ikm.tinkar.terms.KernelConcept;
import dev.ikm.tinkar.terms.PatternFacade;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Declares block notation as knowledge (IKE-Network/ike-issues#1468, rows BN1 to BN7;
 * ike-lab-documents topics {@code dev-block-notation} and its six parts). KEC, 2026-12-08: "Yes
 * to all six decisions".
 *
 * <p><b>One more logic.</b> Block notation is an expression language beside CQL, ECL and EL++,
 * with a dialect and a dialect pattern of its own. A block style is the description, in that
 * dialect, of the concept that is the meaning of the block's pattern; the word at the head of a
 * line is the description of the meaning of a field or of a part. Each is declared once, through
 * the keyword binding {@link ExpressionLanguageSet} gives the three logics: the binding, the
 * description spelled as the block spells it, and its acceptability in the dialect. After a
 * rename the new word is Preferred and the old one stays Acceptable, so an old document still
 * reads.
 *
 * <p><b>Five lexical roles and two kinds of value</b> are added for it (rows BN5 and BN7; KEC
 * accepted the eight names with the sort of 2026-12-12): a block style word, a field word, an
 * outline word, a joining word and a qualifier word; a candidate and an identifier.
 *
 * <p><b>Which words a block reads.</b> One word may name two concepts when they are read in
 * different kinds of block: {@code hazard} is a part of a device record and a field of a filed
 * finding. So the concepts a kind of block reads a word for are a set, in a semantic of the block
 * notation words pattern on the concept the block style names. Within one such set no word names
 * two concepts; the set's tests check that (row BN9).
 *
 * <p><b>The rules of a field</b> (row BN6): the kind of value it takes, the parts it may appear
 * beneath, and how many times, as a semantic of the block field rule pattern on the field's
 * concept. ANF's thirty-seven are here, taken from the table Komet's code had
 * ({@code AnfSemantic}); the other blocks follow as each is brought over. One rule is not said
 * by these semantics: a statement has exactly one circumstance across the three kinds.
 *
 * <p><b>What is bound</b> is every block style that has a pattern, nine of them, and the words
 * of those blocks that have a concept. A word with no concept is not bound, and neither is a
 * word that is a value, such as {@code estimated} or {@code favorable}: none of the five roles
 * is for a value, and a value is written as a reference to its concept.
 *
 * <p>The section composes after every block model, since its bindings resume their concepts.
 *
 * <p><b>The fully qualified names are frozen</b> once a published knowledge base carries them:
 * every concept and pattern takes the set's derived identity,
 * {@code T5(d890e06f…, "<name> (IkeFoundation)")}.
 */
final class BlockNotationSet {

    /** Birth FQN of the block notation language. */
    static final String LANGUAGE_FQN = "IKE block notation (IkeFoundation)";

    /** Birth FQN of the block notation dialect. */
    static final String DIALECT_FQN = "Block notation dialect (IkeFoundation)";

    /** Birth FQN of the block notation dialect pattern. */
    static final String DIALECT_PATTERN_FQN = "Block notation dialect pattern (IkeFoundation)";

    /** Birth FQN of the pattern of the words one kind of block reads. */
    static final String WORDS_PATTERN_FQN = "Block notation words pattern (IkeFoundation)";

    /** Birth FQN of the pattern of the rule of one field. */
    static final String RULE_PATTERN_FQN = "Block field rule pattern (IkeFoundation)";

    /** The lexical role of a word of block notation. */
    enum Role {
        /** The word names a kind of block. */
        STYLE("Block style word"),
        /** The word is the head of a field line. */
        FIELD("Field word"),
        /** The word is the head of an outline line. */
        OUTLINE("Outline word"),
        /** The word joins two parts of one line. */
        JOINING("Joining word"),
        /** The word is the name of a qualifier. */
        QUALIFIER("Qualifier word");

        private final String concept;

        Role(String concept) {
            this.concept = concept;
        }

        String fqn() {
            return BlockNotationSet.fqn(concept);
        }
    }

    /**
     * One word of a block.
     *
     * @param word      the word, as a block writes it
     * @param role      its lexical role
     * @param concept   the plain name of the concept it names
     * @param preferred whether a program writes this word for the concept; an Acceptable word is
     *                  read and not written
     */
    record Word(String word, Role role, String concept, boolean preferred) {
    }

    /**
     * One kind of block.
     *
     * @param style   the block style, as a block writes it
     * @param meaning the plain name of the concept the style names: the meaning of the block's pattern
     * @param words   the words the block reads
     */
    record Block(String style, String meaning, List<Word> words) {
    }

    /**
     * The rule of one field or part.
     *
     * @param concept the plain name of the field's or the part's meaning
     * @param kind    the plain name of the operand kind of the value it takes
     * @param beneath the plain names of the parts it may appear beneath
     * @param most    the most times it may appear beneath one part; 0 for any number
     */
    record Rule(String concept, String kind, List<String> beneath, int most) {
    }

    /** The nine kinds of block that have a pattern, each with the words it reads. */
    static final List<Block> BLOCKS = List.of(
            new Block("anf", "ANF statement", List.of(
                    new Word("topic", Role.FIELD, "ANF topic", true),
                    new Word("subject_of_information", Role.FIELD, "ANF subject of information", true),
                    new Word("subject_of_record", Role.FIELD, "ANF subject of record", true),
                    new Word("author", Role.FIELD, "ANF author", true),
                    new Word("statement_time", Role.FIELD, "ANF statement time", true),
                    new Word("timing", Role.FIELD, "ANF timing", true),
                    new Word("purpose", Role.FIELD, "ANF purpose", true),
                    new Word("result", Role.FIELD, "ANF result", true),
                    new Word("disposition", Role.FIELD, "ANF disposition", true),
                    new Word("status", Role.FIELD, "ANF disposition", false),
                    new Word("health_risk", Role.FIELD, "ANF health risk", true),
                    new Word("normal_range", Role.FIELD, "ANF normal range", true),
                    new Word("method", Role.FIELD, "ANF method", true),
                    new Word("device", Role.FIELD, "ANF device", true),
                    new Word("body_site", Role.FIELD, "ANF body site", true),
                    new Word("laterality", Role.FIELD, "ANF laterality", true),
                    new Word("approach", Role.FIELD, "ANF approach", true),
                    new Word("specimen_type", Role.FIELD, "ANF specimen type", true),
                    new Word("specimen_source_site", Role.FIELD, "ANF specimen source site", true),
                    new Word("participant", Role.FIELD, "ANF participant", true),
                    new Word("priority", Role.FIELD, "ANF priority", true),
                    new Word("requested_result", Role.FIELD, "ANF requested result", true),
                    new Word("repetition_period_start", Role.FIELD, "ANF period start", true),
                    new Word("repetition_period_duration", Role.FIELD, "ANF period duration", true),
                    new Word("repetition_event_separation", Role.FIELD, "ANF event separation", true),
                    new Word("repetition_event_duration", Role.FIELD, "ANF event duration", true),
                    new Word("repetition_event_frequency", Role.FIELD, "ANF event frequency", true),
                    new Word("conditional_trigger", Role.FIELD, "ANF conditional trigger", true),
                    new Word("location", Role.FIELD, "ANF location", true),
                    new Word("text", Role.FIELD, "ANF narrative text", true))),
            new Block("decision-tree", "Decision tree", List.of(
                    new Word("decision", Role.OUTLINE, "Decision node", true),
                    new Word("alternative", Role.OUTLINE, "Alternative node", true),
                    new Word("chance", Role.OUTLINE, "Chance node", true),
                    new Word("event", Role.OUTLINE, "Event node", true),
                    new Word("residual", Role.OUTLINE, "Residual", true),
                    new Word("outcome", Role.OUTLINE, "Outcome node", true),
                    new Word("probability", Role.FIELD, "Probability measure", true),
                    new Word("p", Role.FIELD, "Probability measure", false),
                    new Word("money", Role.FIELD, "Money cost measure", true),
                    new Word("health", Role.FIELD, "Health cost measure", true),
                    new Word("count", Role.FIELD, "Count cost measure", true),
                    new Word("parameter", Role.FIELD, "Parameter measure", true),
                    new Word("statement", Role.QUALIFIER, "Statement", true),
                    new Word("input", Role.QUALIFIER, "Input kind", true),
                    new Word("tree", Role.QUALIFIER, "Tree reference", true),
                    new Word("basis", Role.QUALIFIER, "Measure basis", true),
                    new Word("source", Role.QUALIFIER, "Basis source", true),
                    new Word("from", Role.JOINING, "Derived from", true),
                    new Word("of", Role.JOINING, "Derivation operands", true))),
            new Block("graphlet-model", "Graphlet model", List.of(
                    new Word("decision", Role.OUTLINE, "Decision node", true),
                    new Word("alternative", Role.OUTLINE, "Alternative node", true),
                    new Word("chance", Role.OUTLINE, "Chance node", true),
                    new Word("event", Role.OUTLINE, "Event node", true),
                    new Word("residual", Role.OUTLINE, "Residual", true),
                    new Word("outcome", Role.OUTLINE, "Outcome node", true),
                    new Word("probability", Role.FIELD, "Probability measure", true),
                    new Word("p", Role.FIELD, "Probability measure", false),
                    new Word("money", Role.FIELD, "Money cost measure", true),
                    new Word("health", Role.FIELD, "Health cost measure", true),
                    new Word("count", Role.FIELD, "Count cost measure", true),
                    new Word("parameter", Role.FIELD, "Parameter measure", true),
                    new Word("statement", Role.QUALIFIER, "Statement", true),
                    new Word("input", Role.QUALIFIER, "Input kind", true),
                    new Word("tree", Role.QUALIFIER, "Tree reference", true),
                    new Word("basis", Role.QUALIFIER, "Measure basis", true),
                    new Word("source", Role.QUALIFIER, "Basis source", true),
                    new Word("from", Role.JOINING, "Derived from", true),
                    new Word("of", Role.JOINING, "Derivation operands", true))),
            new Block("calculator", "Calculator", List.of(
                    new Word("calculator", Role.OUTLINE, "Calculator node", true),
                    new Word("output", Role.OUTLINE, "Output node", true),
                    new Word("term", Role.OUTLINE, "Equation term node", true),
                    new Word("formula", Role.OUTLINE, "Formula node", true),
                    new Word("input", Role.OUTLINE, "Input node", true),
                    new Word("stratum", Role.OUTLINE, "Stratum node", true),
                    new Word("band", Role.OUTLINE, "Band node", true),
                    new Word("conversion", Role.OUTLINE, "Conversion node", true),
                    new Word("recency", Role.OUTLINE, "Recency node", true),
                    new Word("missing", Role.OUTLINE, "Missing value node", true),
                    new Word("coefficient", Role.OUTLINE, "Coefficient node", true),
                    new Word("scale", Role.QUALIFIER, "Result scale", true),
                    new Word("topic", Role.QUALIFIER, "Input topic constraint", true),
                    new Word("values", Role.QUALIFIER, "Admitted values", true),
                    new Word("required", Role.QUALIFIER, "Required input", true),
                    new Word("when-missing", Role.QUALIFIER, "When missing", true),
                    new Word("basis", Role.QUALIFIER, "Measure basis", true),
                    new Word("source", Role.QUALIFIER, "Basis source", true),
                    new Word("from", Role.JOINING, "Derived from", true),
                    new Word("of", Role.JOINING, "Derivation operands", true))),
            new Block("complex-concept", "Complex concept specification", List.of(
                    new Word("prerequisite", Role.OUTLINE, "Expansion prerequisite", true),
                    new Word("member", Role.OUTLINE, "Expansion member", true),
                    new Word("focused", Role.JOINING, "Focused expansion", true),
                    new Word("uniform", Role.JOINING, "Uniform expansion", true),
                    new Word("and", Role.JOINING, "AND conjunction", true),
                    new Word("or", Role.JOINING, "OR conjunction", true),
                    new Word("unsafe", Role.QUALIFIER, "Unsafe distribution policy", true),
                    new Word("association", Role.QUALIFIER, "Prerequisite association", true))),
            new Block("value-tree", "Value tree", List.of(
                    new Word("goal", Role.OUTLINE, "Goal node", true),
                    new Word("domain", Role.OUTLINE, "Domain node", true),
                    new Word("criterion", Role.OUTLINE, "Criterion node", true),
                    new Word("gate", Role.OUTLINE, "Gate node", true),
                    new Word("polarity", Role.QUALIFIER, "Polarity", true),
                    new Word("better", Role.QUALIFIER, "Better direction", true),
                    new Word("pass", Role.QUALIFIER, "Passing result", true))),
            new Block("effects-table", "Effects table", List.of(
                    new Word("alternative", Role.OUTLINE, "Compared alternative", true),
                    new Word("row", Role.OUTLINE, "Effects row", true),
                    new Word("arm", Role.OUTLINE, "Arm summary", true),
                    new Word("tree", Role.QUALIFIER, "Value tree reference", true),
                    new Word("finding", Role.QUALIFIER, "Cited findings", true),
                    new Word("result", Role.QUALIFIER, "Stated result", true),
                    new Word("source", Role.QUALIFIER, "Basis source", true))),
            new Block("device-record", "Device record", List.of(
                    new Word("device", Role.OUTLINE, "Device node", true),
                    new Word("material", Role.OUTLINE, "Device material node", true),
                    new Word("target", Role.OUTLINE, "Device target node", true),
                    new Word("family", Role.OUTLINE, "Device family node", true),
                    new Word("hazard", Role.OUTLINE, "Device hazard node", true),
                    new Word("states", Role.FIELD, "Statement", false),
                    new Word("members", Role.QUALIFIER, "Family members", true))),
            new Block("findings", "Filed finding", List.of(
                    new Word("finding", Role.OUTLINE, "Filed finding", false),
                    new Word("hazard", Role.FIELD, "Filed hazard", true),
                    new Word("material", Role.FIELD, "Filed against", true),
                    new Word("target", Role.FIELD, "Filed against", false),
                    new Word("source", Role.FIELD, "Finding source", true),
                    new Word("gate", Role.FIELD, "Gate result word", true),
                    new Word("among", Role.QUALIFIER, "Count statement", true))));

    /** The rules of the thirty-seven parts of an ANF statement. */
    static final List<Rule> ANF_RULES = List.of(
            new Rule("ANF statement", "Statement kind", List.of(), 1),
            new Rule("ANF context", "Tuple kind", List.of("ANF statement"), 1),
            new Rule("ANF subject of record", "Concept kind", List.of("ANF context"), 1),
            new Rule("ANF subject of information", "Class kind", List.of("ANF context"), 1),
            new Rule("ANF topic", "Class kind", List.of("ANF context"), 1),
            new Rule("ANF statement type", "Concept kind", List.of("ANF context"), 1),
            new Rule("ANF author", "Concept kind", List.of("ANF context"), 0),
            new Rule("ANF statement time", "Measure kind", List.of("ANF context"), 1),
            new Rule("Performance circumstance", "Tuple kind", List.of("ANF statement"), 1),
            new Rule("Request circumstance", "Tuple kind", List.of("ANF statement"), 1),
            new Rule("Narrative circumstance", "Tuple kind", List.of("ANF statement"), 1),
            new Rule("ANF timing", "Measure kind", List.of("Performance circumstance", "Request circumstance", "Narrative circumstance"), 1),
            new Rule("ANF purpose", "Class kind", List.of("Performance circumstance", "Request circumstance", "Narrative circumstance"), 0),
            new Rule("ANF result", "Measure kind", List.of("Performance circumstance"), 1),
            new Rule("ANF disposition", "Concept kind", List.of("Performance circumstance", "Request circumstance"), 1),
            new Rule("ANF health risk", "Concept kind", List.of("Performance circumstance"), 1),
            new Rule("ANF normal range", "Measure kind", List.of("Performance circumstance"), 1),
            new Rule("ANF method", "Concept kind", List.of("Performance circumstance", "Request circumstance"), 1),
            new Rule("ANF device", "Concept kind", List.of("Performance circumstance", "Request circumstance"), 1),
            new Rule("ANF body site", "Concept kind", List.of("Performance circumstance"), 1),
            new Rule("ANF laterality", "Concept kind", List.of("Performance circumstance"), 1),
            new Rule("ANF approach", "Concept kind", List.of("Performance circumstance"), 1),
            new Rule("ANF specimen type", "Concept kind", List.of("Performance circumstance", "Request circumstance"), 1),
            new Rule("ANF specimen source site", "Concept kind", List.of("Performance circumstance", "Request circumstance"), 1),
            new Rule("ANF participant", "Concept kind", List.of("Performance circumstance", "Request circumstance"), 0),
            new Rule("ANF priority", "Concept kind", List.of("Request circumstance"), 1),
            new Rule("ANF requested result", "Measure kind", List.of("Request circumstance"), 1),
            new Rule("ANF repetition", "Tuple kind", List.of("Request circumstance"), 1),
            new Rule("ANF period start", "Measure kind", List.of("ANF repetition"), 1),
            new Rule("ANF period duration", "Measure kind", List.of("ANF repetition"), 1),
            new Rule("ANF event separation", "Measure kind", List.of("ANF repetition"), 1),
            new Rule("ANF event duration", "Measure kind", List.of("ANF repetition"), 1),
            new Rule("ANF event frequency", "Measure kind", List.of("ANF repetition"), 1),
            new Rule("ANF conditional trigger", "Concept kind", List.of("Request circumstance"), 0),
            new Rule("ANF location", "Concept kind", List.of("Request circumstance"), 1),
            new Rule("ANF narrative text", "Text kind", List.of("Narrative circumstance"), 1),
            new Rule("ANF associated statement", "Statement kind", List.of("ANF statement"), 0));

    private static final EntityProxy.Concept DESCRIPTION_SEMANTIC =
            EntityProxy.Concept.make("Description semantic (SOLOR)", PublicIds.of("81487d5f-6115-51e2-a3b3-93d783888eb8"));

    private static final EntityProxy.Concept IKE_BASE_MODEL_CONCEPT =
            EntityProxy.Concept.make("IKE base model concept", PublicIds.of("bc59d656-83d3-47d8-9507-0e656ea95463"));

    private BlockNotationSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        // ── The logic and its dialect ────────────────────────────────────────
        set.concept(LANGUAGE_FQN).at(inception)
                .synonym("IKE block notation")
                .synonym("Block notation")
                .definition("An expression language: the notation a block of an IKE Document is written"
                        + " in, one line for each field or for each part of an outline. Its words are"
                        + " read and not evaluated. A block style names the concept that is the meaning"
                        + " of the block's pattern, and the word at the head of a line names the meaning"
                        + " of a field or of a part. How a value is written follows from what its field"
                        + " contains: a concept, a measure, a reference to a statement, text, or a"
                        + " candidate.")
                .isA(set.conceptRef("Expression language (IkeFoundation)"));

        set.concept(DIALECT_FQN).at(inception)
                .synonym("Block notation dialect")
                .definition("The dialect of English in which a concept reads as the word a block writes"
                        + " for it: a block style for the meaning of a pattern, and a line word for the"
                        + " meaning of a field or of a part. A program writes the Preferred word and"
                        + " reads every Acceptable one, so a word that was replaced is still read.")
                .isA(set.conceptRef("English Dialect"));

        set.pattern(DIALECT_PATTERN_FQN).at(inception)
                .meaning(KernelConcept.DESCRIPTION_ACCEPTABILITY)
                .purpose(DESCRIPTION_SEMANTIC)
                .field(set.conceptRef(DIALECT_FQN), KernelConcept.DESCRIPTION_ACCEPTABILITY,
                        KernelConcept.COMPONENT_FIELD)
                .synonym("Block notation dialect pattern")
                .definition("Records whether a description is preferred or acceptable in the block"
                        + " notation dialect. One field: that description's acceptability for this"
                        + " dialect.");

        // ── Five lexical roles (row BN5) ─────────────────────────────────────
        ConceptFacade lexicalRole = set.conceptRef("Lexical role (IkeFoundation)");
        role(set, inception, lexicalRole, "Block style word",
                "A lexical role: the word names a kind of block, so the binding names the concept that"
                        + " is the meaning of the block's pattern.");
        role(set, inception, lexicalRole, "Field word",
                "A lexical role: the word is the head of a field line, so the binding names the meaning"
                        + " of the field.");
        role(set, inception, lexicalRole, "Outline word",
                "A lexical role: the word is the head of an outline line.");
        role(set, inception, lexicalRole, "Joining word",
                "A lexical role: the word joins two parts of one line, as \"from\" does.");
        role(set, inception, lexicalRole, "Qualifier word",
                "A lexical role: the word is the name of a qualifier.");

        // ── Two kinds of value (row BN7) ─────────────────────────────────────
        ConceptFacade operandKind = set.conceptRef("Operand kind (IkeFoundation)");
        role(set, inception, operandKind, "Candidate kind",
                "An operand kind: a meaning the knowledge base does not have yet, written with its"
                        + " label.");
        role(set, inception, operandKind, "Identifier kind",
                "An operand kind: an identifier, read as written.");

        // ── The two patterns: the words of a block, and the rule of a field ──
        set.concept(fqn("Block notation model")).at(inception)
                .synonym("Block notation model")
                .definition("What says how a kind of block is written: the pattern of the words a block"
                        + " reads, the pattern of the rule of a field, and what each pattern and each"
                        + " field means. The words themselves are keyword bindings in block notation.")
                .isA(IKE_BASE_MODEL_CONCEPT);
        ConceptFacade model = set.conceptRef(fqn("Block notation model"));
        part(set, inception, model, "Block notation words",
                "The concepts one kind of block reads a word for. Each has a keyword binding in block"
                        + " notation, and within one kind of block no word names two of them. The"
                        + " meaning of the block notation words pattern.");
        part(set, inception, model, "Block field rule",
                "What may be written for one field or part of a block: the kind of value it takes, the"
                        + " parts it may appear beneath, and how many times. The meaning of the block"
                        + " field rule pattern.");
        part(set, inception, model, "Block notation reading",
                "Reading and writing the lines of a block from knowledge, and not from a list in code:"
                        + " the purpose of the block notation words pattern and the block field rule"
                        + " pattern, and of their fields.");
        part(set, inception, model, "Words read",
                "The concepts a kind of block reads a word for: the field of the block notation words"
                        + " pattern.");
        part(set, inception, model, "Field value kind",
                "The kind of value a field takes: an operand kind. A part that groups other parts and"
                        + " has no value of its own takes Tuple kind.");
        part(set, inception, model, "Admitted beneath",
                "The parts a field or a part may appear beneath, by reference; none for the root of a"
                        + " block.");
        part(set, inception, model, "Most occurrences",
                "The most times a field or a part may appear beneath one part: 1 for at most once, and"
                        + " 0 for any number.");

        ConceptFacade reading = set.conceptRef(fqn("Block notation reading"));
        set.pattern(WORDS_PATTERN_FQN).at(inception)
                .meaning(set.conceptRef(fqn("Block notation words")))
                .purpose(reading)
                .field(set.conceptRef(fqn("Words read")), reading, KernelConcept.COMPONENT_ID_SET_FIELD)
                .synonym("Block notation words pattern")
                .definition("The words of one kind of block. Its referenced component is the concept"
                        + " the block style names: the meaning of the block's pattern. Its one field is"
                        + " the set of concepts the block reads a word for.");
        set.pattern(RULE_PATTERN_FQN).at(inception)
                .meaning(set.conceptRef(fqn("Block field rule")))
                .purpose(reading)
                .field(set.conceptRef(fqn("Field value kind")), reading, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Admitted beneath")), reading, KernelConcept.COMPONENT_ID_SET_FIELD)
                .field(set.conceptRef(fqn("Most occurrences")), reading, KernelConcept.INTEGER_FIELD)
                .synonym("Block field rule pattern")
                .definition("The rule of one field or part of a block. Its referenced component is the"
                        + " concept that is the field's or the part's meaning. Its fields are the kind"
                        + " of value it takes, the parts it may appear beneath, and the most times it"
                        + " may appear beneath one of them.");

        // ── Block styles and line words (rows BN3 and BN4) ───────────────────
        // A word a concept has in two kinds of block is bound once.
        Map<String, Word> bound = new LinkedHashMap<>();
        PatternFacade wordsPattern = set.patternRef(WORDS_PATTERN_FQN);
        for (Block block : BLOCKS) {
            ExpressionLanguageSet.blockNotationWord(set.concept(fqn(block.meaning())).at(inception), set,
                    block.style(), set.conceptRef(Role.STYLE.fqn()), true, block.meaning());
            Set<PublicId> read = new LinkedHashSet<>();
            for (Word word : block.words()) {
                read.add(set.conceptRef(fqn(word.concept())).publicId());
                Word earlier = bound.putIfAbsent(word.word() + " names " + word.concept(), word);
                if (earlier != null) {
                    if (!earlier.equals(word)) {
                        throw new IllegalStateException("One word and concept, two roles or acceptabilities: "
                                + word + " and " + earlier);
                    }
                    continue;
                }
                ExpressionLanguageSet.blockNotationWord(set.concept(fqn(word.concept())).at(inception), set,
                        word.word(), set.conceptRef(word.role().fqn()), word.preferred(), word.concept());
            }
            set.concept(fqn(block.meaning())).at(inception)
                    .semantic(wordsPattern, PublicIds.of(set.uuidFor("Block notation words: " + block.style())),
                            PublicIds.set.of(read.toArray(PublicId[]::new)));
        }

        // ── The rules of ANF's parts (row BN6) ───────────────────────────────
        PatternFacade rulePattern = set.patternRef(RULE_PATTERN_FQN);
        for (Rule rule : ANF_RULES) {
            PublicId[] beneath = rule.beneath().stream()
                    .map(parent -> set.conceptRef(fqn(parent)).publicId())
                    .toArray(PublicId[]::new);
            set.concept(fqn(rule.concept())).at(inception)
                    .semantic(rulePattern, PublicIds.of(set.uuidFor("Block field rule: " + rule.concept())),
                            set.conceptRef(fqn(rule.kind())),
                            beneath.length == 0 ? PublicIds.set.empty() : PublicIds.set.of(beneath),
                            rule.most());
        }
    }

    static String fqn(String name) {
        return name + " (IkeFoundation)";
    }

    private static void role(KnowledgeSet set, ActiveStamp stamp, ConceptFacade parent, String name, String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(parent);
    }

    private static void part(KnowledgeSet set, ActiveStamp stamp, ConceptFacade parent, String name, String definition) {
        role(set, stamp, parent, name, definition);
    }
}
