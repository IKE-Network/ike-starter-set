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

import dev.ikm.tinkar.common.id.LongIdSet;
import dev.ikm.tinkar.common.id.PublicIds;
import dev.ikm.tinkar.terms.KernelConcept;
import dev.ikm.tinkar.terms.KernelPattern;
import dev.ikm.tinkar.terms.PatternFacade;
import dev.ikm.tinkar.common.service.CachingService;
import dev.ikm.tinkar.common.service.PrimitiveData;
import dev.ikm.tinkar.common.service.ServiceKeys;
import dev.ikm.tinkar.common.service.ServiceProperties;
import dev.ikm.tinkar.coordinate.Calculators;
import dev.ikm.tinkar.coordinate.language.calculator.LanguageCalculator;
import dev.ikm.tinkar.coordinate.stamp.calculator.Latest;
import dev.ikm.tinkar.coordinate.stamp.calculator.StampCalculator;
import dev.ikm.tinkar.entity.EntityService;
import dev.ikm.tinkar.entity.FieldDefinitionForEntity;
import dev.ikm.tinkar.entity.PatternEntityVersion;
import dev.ikm.tinkar.entity.SemanticEntityVersion;
import dev.ikm.tinkar.entity.builder.KnowledgeSet;
import dev.ikm.tinkar.entity.builder.generator.AxiomDecompiler;
import dev.ikm.tinkar.entity.graph.DiTreeEntity;
import dev.ikm.tinkar.terms.EntityFacade;
import dev.ikm.tinkar.terms.EntityProxy;
import org.eclipse.collections.api.list.ImmutableList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The query-operator gate (IKE-Network/ike-issues#1089). Every keyword binding, denotation,
 * literal, relation, and dialect-scoped name in the set is read back from the written store
 * and the obligations decidable here are run: the well-typedness rules, the overload rule
 * (one keyword naming two constructs in one logic only when their operand kinds differ),
 * the per-logic rosters, the naming discipline (a generic's instances are named by layer
 * qualifier plus the shared word, US English preferred name qualified, the bare keyword
 * only in the logic's own dialect), the generics' exact children, and the finite obligation
 * that admits CQL's Boolean keywords by identity — CQL's specified three-valued tables
 * reproduced by bounds arithmetic on the presence literals' bounds, read from the set.
 * Concept-set obligations run over the reasoner conformance kit
 * (IKE-Network/ike-issues#1092).
 */
class ExpressionLanguageIT {

    private static KnowledgeSet set;
    private static StampCalculator calculator;
    private static LanguageCalculator fqnCalculator;

    private static long keywordPatternNid;
    private static long denotationPatternNid;
    private static long literalPatternNid;
    private static long relationPatternNid;

    private static long operatorKeywordNid;
    private static long typeKeywordNid;
    private static long literalKeywordNid;
    private static long functionNameNid;
    private static long unitKeywordNid;
    private static long declarationKeywordNid;
    private static long conservativeExtensionNid;
    private static long logicalEquivalenceNid;
    private static long definitionalExtensionNid;
    private static long operandKindRootNid;
    private static long presenceMeasureKindNid;

    private static long cqlNid;
    private static long eclNid;
    private static long elNid;
    private static long genericAndNid;
    private static long genericOrNid;

    /** Operator nid → (operand kind, result kind, arity) nids. */
    private static final Map<Long, long[]> DENOTATIONS = new HashMap<>();
    /** Literal nid → (result kind nid, lower bound, upper bound). */
    private static final Map<Long, long[]> LITERALS = new HashMap<>();
    /** Extending construct nid → (core construct nid, relation nid). */
    private static final Map<Long, long[]> RELATIONS = new HashMap<>();
    /** Logic nid → keyword text → nids of what the keyword names (usually one). */
    private static final Map<Long, Map<String, List<Long>>> KEYWORDS = new HashMap<>();
    /** Logic nid → keyword text → lexical role nid. */
    private static final Map<Long, Map<String, Long>> ROLES = new HashMap<>();
    /** Logic nid → its dialect pattern. */
    private static final Map<Long, PatternFacade> DIALECTS = new HashMap<>();
    /** The eight operand kinds beneath the root. */
    private static final Set<Long> KINDS = new HashSet<>();
    /** Generic nid → nids of the concepts whose latest stated parents include it. */
    private static final Map<Long, Set<Long>> CHILDREN = new HashMap<>();
    /** Operand kind nid → the layer qualifier its instances' names begin with. */
    private static final Map<Long, String> QUALIFIERS = new HashMap<>();

    // ── Block notation (IKE-Network/ike-issues#1468) ─────────────────────
    private static long notationNid;

    /** One keyword binding of block notation: the word, its lexical role, and the concept it names. */
    private record NotationWord(String word, long roleNid, long conceptNid) {
    }

    /** The rule of one field or part: the kind of value, the parts it may appear beneath, and how often. */
    private record FieldRule(long kindNid, Set<Long> beneath, int most) {
    }

    private static final List<NotationWord> NOTATION_WORDS = new ArrayList<>();
    /** Block style concept nid → nids of the concepts that kind of block reads a word for. */
    private static final Map<Long, Set<Long>> BLOCK_WORDS = new HashMap<>();
    /** Field concept nid → its rule. */
    private static final Map<Long, FieldRule> FIELD_RULES = new HashMap<>();
    /** Pattern meaning nid → nids of the patterns with that meaning. */
    private static final Map<Long, List<Long>> PATTERNS_BY_MEANING = new HashMap<>();

    @BeforeAll
    static void composeWriteAndRead() throws Exception {
        CachingService.clearAll();
        ServiceProperties.set(ServiceKeys.DATA_STORE_ROOT,
                Files.createTempDirectory("ike-expression-language").toFile());
        PrimitiveData.selectControllerByName("Load Memory-Only 64-bit Store");
        PrimitiveData.start();
        set = new IkeSource().compose();
        set.write();
        calculator = Calculators.Stamp.DevelopmentLatestActiveOnly();
        fqnCalculator = Calculators.Language.UsEnglishFullyQualifiedName(calculator.stampCoordinate());

        keywordPatternNid = set.patternRef(ExpressionLanguageSet.KEYWORD_PATTERN_FQN).nid();
        denotationPatternNid = set.patternRef(ExpressionLanguageSet.DENOTATION_PATTERN_FQN).nid();
        literalPatternNid = set.patternRef(ExpressionLanguageSet.LITERAL_PATTERN_FQN).nid();
        relationPatternNid = set.patternRef(ExpressionLanguageSet.RELATION_PATTERN_FQN).nid();

        operatorKeywordNid = nid("Operator keyword (IkeFoundation)");
        typeKeywordNid = nid("Type keyword (IkeFoundation)");
        literalKeywordNid = nid("Literal keyword (IkeFoundation)");
        functionNameNid = nid("Function name (IkeFoundation)");
        unitKeywordNid = nid("Unit keyword (IkeFoundation)");
        declarationKeywordNid = nid("Declaration keyword (IkeFoundation)");
        conservativeExtensionNid = nid("Conservative extension (IkeFoundation)");
        logicalEquivalenceNid = nid("Logical equivalence (IkeFoundation)");
        definitionalExtensionNid = nid("Definitional extension (IkeFoundation)");
        operandKindRootNid = nid("Operand kind (IkeFoundation)");
        presenceMeasureKindNid = nid("Presence measure kind (IkeFoundation)");
        for (String kind : List.of("Class", "Axiom", "Concept", "Concept set", "Measure",
                "Presence measure", "Statement", "Measure list", "Set", "Statement set", "Subject set")) {
            KINDS.add(nid(kind + " kind (IkeFoundation)"));
        }
        QUALIFIERS.put(nid("Class kind (IkeFoundation)"), "EL++ ");
        QUALIFIERS.put(nid("Concept set kind (IkeFoundation)"), "Concept set ");
        QUALIFIERS.put(nid("Statement set kind (IkeFoundation)"), "Statement set ");
        QUALIFIERS.put(presenceMeasureKindNid, "Presence ");
        QUALIFIERS.put(nid("Subject set kind (IkeFoundation)"), "Subject set ");
        QUALIFIERS.put(nid("Set kind (IkeFoundation)"), "Set ");
        QUALIFIERS.put(operandKindRootNid, "Generic ");

        cqlNid = nid("Clinical Quality Language (IkeFoundation)");
        eclNid = nid("SNOMED CT Expression Constraint Language (IkeFoundation)");
        elNid = nid("EL++ (IkeFoundation)");
        DIALECTS.put(cqlNid, set.patternRef(ExpressionLanguageSet.CQL_DIALECT_PATTERN_FQN));
        DIALECTS.put(eclNid, set.patternRef(ExpressionLanguageSet.ECL_DIALECT_PATTERN_FQN));
        DIALECTS.put(elNid, set.patternRef(ExpressionLanguageSet.EL_DIALECT_PATTERN_FQN));
        notationNid = nid(BlockNotationSet.LANGUAGE_FQN);
        DIALECTS.put(notationNid, set.patternRef(BlockNotationSet.DIALECT_PATTERN_FQN));
        genericAndNid = nid(ExpressionLanguageSet.GENERIC_AND_FQN);
        genericOrNid = nid(ExpressionLanguageSet.GENERIC_OR_FQN);

        EntityService.get().forEachSemanticOfPattern(denotationPatternNid, semantic -> {
            ImmutableList<Object> fields = latestFields(semantic.nid());
            DENOTATIONS.put(semantic.referencedComponentNid(),
                    new long[] {nidOf(fields.get(0)), nidOf(fields.get(1)), nidOf(fields.get(2))});
        });
        EntityService.get().forEachSemanticOfPattern(literalPatternNid, semantic -> {
            ImmutableList<Object> fields = latestFields(semantic.nid());
            LITERALS.put(semantic.referencedComponentNid(),
                    new long[] {nidOf(fields.get(0)), (Integer) fields.get(1), (Integer) fields.get(2)});
        });
        EntityService.get().forEachSemanticOfPattern(relationPatternNid, semantic -> {
            ImmutableList<Object> fields = latestFields(semantic.nid());
            RELATIONS.put(semantic.referencedComponentNid(),
                    new long[] {nidOf(fields.get(0)), nidOf(fields.get(1))});
        });
        EntityService.get().forEachSemanticOfPattern(keywordPatternNid, semantic -> {
            ImmutableList<Object> fields = latestFields(semantic.nid());
            long language = nidOf(fields.get(0));
            String keyword = (String) fields.get(1);
            long role = nidOf(fields.get(2));
            KEYWORDS.computeIfAbsent(language, ignored -> new HashMap<>())
                    .computeIfAbsent(keyword, ignored -> new ArrayList<>())
                    .add(semantic.referencedComponentNid());
            Long previousRole = ROLES.computeIfAbsent(language, ignored -> new HashMap<>())
                    .put(keyword, role);
            if (language == notationNid) {
                // A word of block notation has its role by the kind of block: input heads an
                // outline line of a calculator and is a qualifier in a decision tree.
                NOTATION_WORDS.add(new NotationWord(keyword, role, semantic.referencedComponentNid()));
                return;
            }
            assertTrue(previousRole == null || previousRole == role,
                    "Keyword '" + keyword + "' bound with two lexical roles in " + fqn(language));
        });
        EntityService.get().forEachSemanticOfPattern(
                set.patternRef(BlockNotationSet.WORDS_PATTERN_FQN).nid(), semantic -> {
                    Set<Long> read = new HashSet<>();
                    ((LongIdSet) latestFields(semantic.nid()).get(0)).forEach(read::add);
                    BLOCK_WORDS.put(semantic.referencedComponentNid(), read);
                });
        EntityService.get().forEachSemanticOfPattern(
                set.patternRef(BlockNotationSet.RULE_PATTERN_FQN).nid(), semantic -> {
                    ImmutableList<Object> fields = latestFields(semantic.nid());
                    Set<Long> beneath = new HashSet<>();
                    ((LongIdSet) fields.get(1)).forEach(beneath::add);
                    FIELD_RULES.put(semantic.referencedComponentNid(),
                            new FieldRule(nidOf(fields.get(0)), beneath, (Integer) fields.get(2)));
                });
        EntityService.get().forEachPatternEntity(pattern -> {
            Latest<PatternEntityVersion> latest = calculator.latest(pattern.nid());
            if (latest.isPresent()) {
                PATTERNS_BY_MEANING.computeIfAbsent(latest.get().semanticMeaningNid(), ignored -> new ArrayList<>())
                        .add(pattern.nid());
            }
        });
        Set<Long> generics = Set.of(genericAndNid, genericOrNid);
        EntityService.get().forEachConceptEntity(concept -> {
            for (long parent : latestIsAParents(concept.nid())) {
                if (generics.contains(parent)) {
                    CHILDREN.computeIfAbsent(parent, ignored -> new HashSet<>()).add(concept.nid());
                }
            }
        });
    }

    @AfterAll
    static void stop() {
        PrimitiveData.stop();
    }

    private static long nid(String fqn) {
        return set.conceptRef(fqn).nid();
    }

    private static long nidOf(Object fieldValue) {
        assertTrue(fieldValue instanceof EntityFacade,
                "Expected a component field value, got " + fieldValue);
        return ((EntityFacade) fieldValue).nid();
    }

    private static ImmutableList<Object> latestFields(long semanticNid) {
        Latest<SemanticEntityVersion> latest = calculator.latest(semanticNid);
        assertTrue(latest.isPresent(), "No latest active version for semantic " + semanticNid);
        return latest.get().fieldValues();
    }

    /** Whether a relation's extending concept is one of the catalog's ELM System types. */
    private static boolean isTypeRelation(long extendingNid) {
        return fqn(extendingNid).startsWith("ELM System ");
    }

    /** A relation whose extending side is a node kind of the catalog (IKE-Network/ike-issues#1116). */
    private static boolean isNodeKindRelation(long extendingNid) {
        String fqn = fqn(extendingNid);
        return fqn.startsWith("ELM ") && fqn.endsWith(" (ELM)") && !isTypeRelation(extendingNid);
    }

    @Test
    @DisplayName("Every ELM System type relates to one of our concepts by an admitted kind, and only once")
    void everySystemTypeRelatesToOneOfOurConcepts() {
        Set<String> types = new java.util.TreeSet<>();
        Set<Long> targets = Set.of(nid("Measure kind (IkeFoundation)"), nid("Presence measure kind (IkeFoundation)"),
                nid("Concept kind (IkeFoundation)"), nid("Concept set kind (IkeFoundation)"),
                nid("Operand kind (IkeFoundation)"), nid("Measure ratio (IkeFoundation)"), KernelConcept.STRING.nid());
        Set<Long> admitted = Set.of(nid("Identity (IkeFoundation)"), logicalEquivalenceNid,
                definitionalExtensionNid, conservativeExtensionNid);
        for (Map.Entry<Long, long[]> relation : RELATIONS.entrySet()) {
            if (!isTypeRelation(relation.getKey())) {
                continue;
            }
            String type = fqn(relation.getKey());
            assertTrue(types.add(type), type + " relates more than once");
            assertTrue(targets.contains(relation.getValue()[0]),
                    type + " relates to " + fqn(relation.getValue()[0]) + ", which is not one of our value concepts");
            assertTrue(admitted.contains(relation.getValue()[1]),
                    type + " claims an unadmitted relation " + fqn(relation.getValue()[1]));
        }
        assertEquals(23, types.size(), "the 23 System types, each related once: " + types);
        // The three concepts the pass added exist with the plain definitions.
        for (String added : List.of("Dimensionless number (IkeFoundation)", "Time of day (IkeFoundation)",
                "Measure ratio (IkeFoundation)")) {
            assertTrue(calculator.latest(nid(added)).isPresent(), added + " exists");
        }
    }

    @Test
    @DisplayName("Boolean is presence by the three-row table: true Present, false Absent, null Indeterminate")
    void booleanIsPresenceByTheThreeRowTable() {
        long[] relation = RELATIONS.get(nid("ELM System Boolean (ELM)"));
        assertNotNull(relation, "ELM System Boolean relates");
        assertEquals(nid("Presence measure kind (IkeFoundation)"), relation[0]);
        assertEquals(logicalEquivalenceNid, relation[1]);
        // The table: each CQL truth value lands on exactly one presence literal, and each literal is one value.
        Map<Boolean, String> table = new HashMap<>();
        table.put(Boolean.TRUE, "Present literal (IkeFoundation)");
        table.put(Boolean.FALSE, "Absent literal (IkeFoundation)");
        table.put(null, "Indeterminate literal (IkeFoundation)");
        Set<Long> landed = new HashSet<>();
        for (Map.Entry<Boolean, String> row : table.entrySet()) {
            long literal = nid(row.getValue());
            assertTrue(calculator.latest(literal).isPresent(), row.getValue() + " exists");
            assertTrue(landed.add(literal), "two truth values land on " + row.getValue());
        }
        assertEquals(3, landed.size());
    }

    private static String fqn(long nid) {
        return fqnCalculator.getFullyQualifiedNameText(EntityProxy.Concept.make(nid))
                .orElse(PrimitiveData.text(nid));
    }

    private static String withoutTag(String fullyQualifiedName) {
        return fullyQualifiedName.replaceAll("\\s*\\([^()]*\\)\\s*$", "");
    }

    private static long only(long language, String keyword) {
        List<Long> named = KEYWORDS.get(language).get(keyword);
        assertNotNull(named, "No binding for '" + keyword + "' in " + fqn(language));
        assertEquals(1, named.size(), "'" + keyword + "' names more than one thing in " + fqn(language));
        return named.get(0);
    }

    private static Set<Long> latestIsAParents(long componentNid) {
        Set<Long> parents = new HashSet<>();
        calculator.forEachSemanticVersionForComponentOfPattern(
                EntityProxy.Concept.make(componentNid),
                KernelPattern.EL_PLUS_PLUS_STATED_AXIOMS_PATTERN,
                (semanticVersion, entityVersion, patternVersion) -> {
                    DiTreeEntity tree = (DiTreeEntity) semanticVersion.fieldValues().get(0);
                    AxiomDecompiler.Result result = AxiomDecompiler.decompile(tree);
                    if (result.simpleIsA()) {
                        result.parents().forEach(parent -> parents.add(parent.nid()));
                    }
                });
        return parents;
    }

    /** A regular-name description of a concept: its nid and its text. */
    private record Name(long descriptionNid, String text) {
    }

    private static List<Name> regularNamesOf(long conceptNid) {
        List<Name> names = new ArrayList<>();
        calculator.forEachSemanticVersionForComponentOfPattern(
                EntityProxy.Concept.make(conceptNid), KernelPattern.DESCRIPTION_PATTERN,
                (semanticVersion, entityVersion, patternVersion) -> {
                    ImmutableList<Object> fields = semanticVersion.fieldValues();
                    if (nidOf(fields.get(3)) == KernelConcept.REGULAR_NAME_DESCRIPTION_TYPE.nid()) {
                        names.add(new Name(semanticVersion.nid(), (String) fields.get(1)));
                    }
                });
        return names;
    }

    private static Set<Long> acceptabilitiesOf(long descriptionNid, PatternFacade dialectPattern) {
        Set<Long> acceptabilities = new HashSet<>();
        calculator.forEachSemanticVersionForComponentOfPattern(
                EntityProxy.Semantic.make(descriptionNid), dialectPattern,
                (semanticVersion, entityVersion, patternVersion) ->
                        acceptabilities.add(nidOf(semanticVersion.fieldValues().get(0))));
        return acceptabilities;
    }

    // ── Well-typedness ──────────────────────────────────────────────────

    @Test
    @DisplayName("Every relation's two constructs carry a denotation and claim one of the three relations")
    void everyRelationIsTypedAndAdmitted() {
        assertFalse(RELATIONS.isEmpty(), "The set declares relation assertions");
        Set<Long> admitted = Set.of(conservativeExtensionNid, logicalEquivalenceNid, definitionalExtensionNid);
        for (Map.Entry<Long, long[]> relation : RELATIONS.entrySet()) {
            long extending = relation.getKey();
            long core = relation.getValue()[0];
            if (isTypeRelation(extending) || isNodeKindRelation(extending)) {
                continue; // a type or a node kind carries no denotation; their own gates check them
            }
            assertNotNull(DENOTATIONS.get(extending), "Untyped extending construct: " + fqn(extending));
            assertNotNull(DENOTATIONS.get(core), "Untyped core construct: " + fqn(core));
            assertTrue(admitted.contains(relation.getValue()[1]),
                    fqn(extending) + " claims an unadmitted relation " + fqn(relation.getValue()[1]));
        }
    }

    @Test
    @DisplayName("A logical equivalence agrees with its core in operand kind, result kind, and arity")
    void logicalEquivalencesAgreeInAllDimensions() {
        List<String> checked = new ArrayList<>();
        for (Map.Entry<Long, long[]> relation : RELATIONS.entrySet()) {
            if (relation.getValue()[1] != logicalEquivalenceNid || isTypeRelation(relation.getKey())
                    || isNodeKindRelation(relation.getKey())) {
                continue;
            }
            long[] extending = DENOTATIONS.get(relation.getKey());
            long[] core = DENOTATIONS.get(relation.getValue()[0]);
            String claim = fqn(relation.getKey()) + " is logically equivalent to " + fqn(relation.getValue()[0]);
            for (int dimension = 0; dimension < 3; dimension++) {
                assertEquals(core[dimension], extending[dimension],
                        "Denotation dimension " + dimension + " differs: " + claim);
            }
            checked.add(claim);
        }
        assertFalse(checked.isEmpty(), "The set declares logical equivalences");
    }

    @Test
    @DisplayName("A conservative extension agrees with its core in operand kind, result kind, and arity")
    void conservativeExtensionsAgreeInKindsAndArity() {
        for (Map.Entry<Long, long[]> relation : RELATIONS.entrySet()) {
            if (relation.getValue()[1] != conservativeExtensionNid) {
                continue;
            }
            long[] extending = DENOTATIONS.get(relation.getKey());
            long[] core = DENOTATIONS.get(relation.getValue()[0]);
            String claim = fqn(relation.getKey()) + " conservatively extends " + fqn(relation.getValue()[0]);
            for (int dimension = 0; dimension < 3; dimension++) {
                assertEquals(core[dimension], extending[dimension],
                        "Denotation dimension " + dimension + " differs: " + claim);
            }
        }
    }

    // ── Bindings ────────────────────────────────────────────────────────

    @Test
    @DisplayName("A binding names what its lexical role says: an operator or function with a denotation, a kind, a literal with bounds, a unit of time, or a declared thing that is a kind or a typed operator")
    void bindingsNameWhatTheirRoleSays() {
        long bindings = 0;
        long unitOfTime = nid("Unit of time (IkeFoundation)");
        for (Map.Entry<Long, Map<String, List<Long>>> logic : KEYWORDS.entrySet()) {
            if (logic.getKey() == notationNid) {
                continue;   // block notation's five roles: blockNotationWordsNameWhatTheirRoleSays
            }
            for (Map.Entry<String, List<Long>> keyword : logic.getValue().entrySet()) {
                long role = ROLES.get(logic.getKey()).get(keyword.getKey());
                for (long named : keyword.getValue()) {
                    String where = "'" + keyword.getKey() + "' in " + fqn(logic.getKey());
                    if (role == operatorKeywordNid || role == functionNameNid) {
                        assertNotNull(DENOTATIONS.get(named), where + " names an untyped operator " + fqn(named));
                    } else if (role == typeKeywordNid) {
                        assertTrue(KINDS.contains(named), where + " names " + fqn(named) + ", not a kind");
                    } else if (role == literalKeywordNid) {
                        assertNotNull(LITERALS.get(named), where + " names " + fqn(named) + ", not a literal");
                    } else if (role == unitKeywordNid) {
                        assertTrue(latestIsAParents(named).contains(unitOfTime),
                                where + " names " + fqn(named) + ", not a unit of time");
                    } else if (role == declarationKeywordNid) {
                        assertTrue(KINDS.contains(named) || DENOTATIONS.get(named) != null,
                                where + " names " + fqn(named) + ", neither a kind nor a typed operator");
                    } else {
                        throw new AssertionError(where + " has unexpected lexical role " + fqn(role));
                    }
                    bindings++;
                }
            }
        }
        assertTrue(bindings > 0, "The set declares keyword bindings");
    }

    @Test
    @DisplayName("One keyword names two constructs in one logic only when their operand kinds differ")
    void overloadsAreDistinguishedByKind() {
        for (Map.Entry<Long, Map<String, List<Long>>> logic : KEYWORDS.entrySet()) {
            if (logic.getKey() == notationNid) {
                continue;   // block notation tells two concepts apart by the kind of block: oneWordOneConceptInABlock
            }
            for (Map.Entry<String, List<Long>> keyword : logic.getValue().entrySet()) {
                List<Long> named = keyword.getValue();
                if (named.size() < 2) {
                    continue;
                }
                Set<Long> operandKinds = new HashSet<>();
                for (long construct : named) {
                    long[] denotation = DENOTATIONS.get(construct);
                    assertNotNull(denotation, "Overloaded keyword names an untyped construct " + fqn(construct));
                    operandKinds.add(denotation[0]);
                }
                assertEquals(named.size(), operandKinds.size(),
                        "'" + keyword.getKey() + "' in " + fqn(logic.getKey())
                                + " names constructs that share an operand kind — an ambiguity, not an overload");
            }
        }
    }

    @Test
    @DisplayName("Each logic's allowed constructs are exactly its keyword bindings")
    void logicRostersAreExactlyTheBindings() {
        assertEquals(Set.of(
                        "and", "or", "not", "exists", "in", "intersect", "union", "except", "where",
                        "<", "<=", ">", ">=", "=", "same as", "between", "during", "included in", "includes",
                        "contains", "overlaps", "before", "after",
                        "+", "-", "*", "/", "start of", "end of", "width of", "duration between", "duration of",
                        "Count", "Sum", "Min", "Max", "Avg", "Median",
                        "on or before", "before or on", "on or after", "after or on", "within",
                        "difference between", "date from",
                        "millisecond", "milliseconds", "second", "seconds", "minute", "minutes",
                        "hour", "hours", "day", "days", "week", "weeks", "month", "months",
                        "year", "years",
                        "collapse", "expand",
                        "if", "case", "implies", "xor", "is null", "is true", "is false",
                        "with", "without",
                        "valueset", "code", "concept",
                        "convert",
                        "AllTrue", "AnyTrue",
                        "Boolean", "Integer", "Decimal", "Quantity", "Interval", "Date", "DateTime", "Time",
                        "Code", "Concept",
                        "true", "false", "null"),
                KEYWORDS.get(cqlNid).keySet(), "CQL roster");
        assertEquals(Set.of("<", "<<", ">", ">>", "AND", "OR", "MINUS", "^", ":",
                        "<=", ">=", "=", "{ }", "[ ]", ".",
                        "+HISTORY", "+HISTORY-MIN", "+HISTORY-MOD", "+HISTORY-MAX",
                        "{{ M }}", "^ [ ]",
                        "*", "<!", "<<!", ">!", ">>!", "!!>", "!!<", "^R",
                        "{{ C active }}", "{{ C moduleId }}", "{{ C effectiveTime }}", "{{ C pathId }}"),
                KEYWORDS.get(eclNid).keySet(), "ECL roster");
        assertEquals(Set.of("AND"), KEYWORDS.get(elNid).keySet(),
                "EL++ has no surface syntax; its one keyword is the set's own rendering of its conjunction");
        Set<String> notationRoster = new TreeSet<>();
        for (BlockNotationSet.Block block : BlockNotationSet.BLOCKS) {
            notationRoster.add(block.style());
            block.words().forEach(word -> notationRoster.add(word.word()));
        }
        assertEquals(notationRoster, new TreeSet<>(KEYWORDS.get(notationNid).keySet()), "Block notation roster");
        assertEquals(4, KEYWORDS.size(), "CQL, ECL, EL++ and block notation are the only logics with bindings");
    }

    @Test
    @DisplayName("Every keyword binding gives its construct a dialect-scoped name spelled as the logic spells it, one preferred per construct")
    void dialectNamesMatchBindings() {
        long checked = 0;
        for (Map.Entry<Long, Map<String, List<Long>>> logic : KEYWORDS.entrySet()) {
            PatternFacade dialect = DIALECTS.get(logic.getKey());
            assertNotNull(dialect, "No dialect pattern for " + fqn(logic.getKey()));
            Map<Long, Integer> preferredPerConstruct = new HashMap<>();
            for (Map.Entry<String, List<Long>> keyword : logic.getValue().entrySet()) {
                for (long named : keyword.getValue()) {
                    boolean found = false;
                    for (Name name : regularNamesOf(named)) {
                        if (!name.text().equals(keyword.getKey())) {
                            continue;
                        }
                        Set<Long> acceptabilities = acceptabilitiesOf(name.descriptionNid(), dialect);
                        if (acceptabilities.contains(KernelConcept.PREFERRED.nid())) {
                            preferredPerConstruct.merge(named, 1, Integer::sum);
                            found = true;
                        } else if (acceptabilities.contains(EntityProxy.Concept.make("Acceptable (SOLOR)", PublicIds.of("12b9e103-060e-3256-9982-18c1191af60e")).nid())) {
                            found = true;
                        }
                    }
                    assertTrue(found, "'" + keyword.getKey() + "' in " + fqn(logic.getKey())
                            + " has no " + withoutTag(fqn(logic.getKey())) + "-dialect name on " + fqn(named));
                    checked++;
                }
            }
            for (Map.Entry<Long, Integer> preferred : preferredPerConstruct.entrySet()) {
                assertEquals(1, preferred.getValue(), fqn(preferred.getKey()) + " has more than one preferred name in "
                        + fqn(logic.getKey()));
            }
        }
        assertTrue(checked > 0);
    }

    // ── One AND, three places ────────────────────────────────────────────

    @Test
    @DisplayName("The generics' children are exactly the layer instances, and every keyword binds to an instance")
    void genericsHaveExactlyTheLayerInstances() {
        long elAnd = nid(ExpressionLanguageSet.EL_AND_FQN);
        long setAnd = nid("Set AND (IkeFoundation)");
        long presenceAnd = nid("Presence AND (IkeFoundation)");
        assertEquals(Set.of(elAnd, setAnd, presenceAnd), CHILDREN.get(genericAndNid),
                "Generic AND has exactly three instances");
        assertEquals(Set.of(nid("Set OR (IkeFoundation)"), nid("Presence OR (IkeFoundation)")), CHILDREN.get(genericOrNid),
                "Generic OR has exactly two instances — EL++ has no OR");

        assertEquals(presenceAnd, only(cqlNid, "and"));
        assertEquals(setAnd, only(eclNid, "AND"));
        assertEquals(setAnd, only(cqlNid, "intersect"));
        assertEquals(elAnd, only(elNid, "AND"));
        for (Map<String, List<Long>> roster : KEYWORDS.values()) {
            for (List<Long> named : roster.values()) {
                for (long construct : named) {
                    assertTrue(construct != genericAndNid && construct != genericOrNid,
                            "A keyword binds to a generic: " + fqn(construct));
                }
            }
        }
    }

    @Test
    @DisplayName("Naming discipline: an instance is its layer qualifier plus the generic's word, a word shared at the seam written once, and its US English preferred name is that qualified name")
    void namingDisciplineHolds() {
        long checked = 0;
        for (Map.Entry<Long, Set<Long>> generic : CHILDREN.entrySet()) {
            String word = withoutTag(fqn(generic.getKey())).replaceFirst("^Generic ", "");
            for (long instance : generic.getValue()) {
                long[] denotation = DENOTATIONS.get(instance);
                assertNotNull(denotation, "Untyped instance " + fqn(instance));
                String qualifier = QUALIFIERS.get(denotation[0]);
                assertNotNull(qualifier, "No layer qualifier for operand kind " + fqn(denotation[0]));
                String expected = qualifiedName(qualifier, word);
                assertEquals(expected, withoutTag(fqn(instance)), "Fully qualified name of an instance");
                boolean preferredIsQualified = false;
                for (Name name : regularNamesOf(instance)) {
                    if (name.text().equals(expected)
                            && acceptabilitiesOf(name.descriptionNid(), KernelPattern.US_DIALECT_PATTERN)
                                    .contains(KernelConcept.PREFERRED.nid())) {
                        preferredIsQualified = true;
                    }
                }
                assertTrue(preferredIsQualified, "US English preferred name of " + fqn(instance) + " is not " + expected);
                checked++;
            }
        }
        assertEquals(5, checked, "Three AND and two OR instances checked");
    }

    /**
     * The layer qualifier followed by the generic's word, with a word the two share at
     * the seam written once: "Concept set " and "set difference" give "Concept set
     * difference", while "EL++ " and "AND" give "EL++ AND".
     */
    private static String qualifiedName(String qualifier, String word) {
        int space = word.indexOf(' ');
        String firstWord = space < 0 ? word : word.substring(0, space);
        String trimmedQualifier = qualifier.trim();
        if (trimmedQualifier.equals(firstWord) || trimmedQualifier.endsWith(" " + firstWord)) {
            return qualifier + word.substring(firstWord.length()).trim();
        }
        return qualifier + word;
    }

    // ── Measure operators: a measure in, a measure out ────────────────────

    @Test
    @DisplayName("Every measure operator takes measures and yields a measure, and CQL's arithmetic and bound keywords name them")
    void measureOperatorsTakeAndYieldMeasures() {
        long measureKind = nid("Measure kind (IkeFoundation)");
        long measureOperator = nid("Measure operator (IkeFoundation)");
        Map<String, String> arities = Map.of(
                "Measure addition", "Variadic", "Measure subtraction", "Binary",
                "Measure multiplication", "Variadic", "Measure division", "Binary",
                "Measure lower bound", "Unary", "Measure upper bound", "Unary", "Measure width", "Unary");
        for (Map.Entry<String, String> operator : arities.entrySet()) {
            long operatorNid = nid(operator.getKey() + " (IkeFoundation)");
            long[] denotation = DENOTATIONS.get(operatorNid);
            assertNotNull(denotation, "Untyped " + operator.getKey());
            assertEquals(measureKind, denotation[0], operator.getKey() + " takes measures");
            assertEquals(measureKind, denotation[1], operator.getKey() + " yields a measure");
            assertEquals(nid(operator.getValue() + " (IkeFoundation)"), denotation[2], operator.getKey() + " arity");
            assertTrue(latestIsAParents(operatorNid).contains(measureOperator),
                    operator.getKey() + " is a measure operator");
        }
        assertEquals(nid("Measure addition (IkeFoundation)"), only(cqlNid, "+"));
        assertEquals(nid("Measure subtraction (IkeFoundation)"), only(cqlNid, "-"));
        assertEquals(nid("Measure subtraction (IkeFoundation)"), only(cqlNid, "duration between"));
        assertEquals(nid("Measure multiplication (IkeFoundation)"), only(cqlNid, "*"));
        assertEquals(nid("Measure division (IkeFoundation)"), only(cqlNid, "/"));
        assertEquals(nid("Measure lower bound (IkeFoundation)"), only(cqlNid, "start of"));
        assertEquals(nid("Measure upper bound (IkeFoundation)"), only(cqlNid, "end of"));
        assertEquals(nid("Measure width (IkeFoundation)"), only(cqlNid, "width of"));
        assertEquals(nid("Measure width (IkeFoundation)"), only(cqlNid, "duration of"));
    }

    @Test
    @DisplayName("Aggregates take a measure list and yield a measure, the projection produces the list, the selections keep statements, and CQL's function names bind to the aggregates")
    void aggregatesProjectionAndSelectionsAreTyped() {
        long measureKind = nid("Measure kind (IkeFoundation)");
        long measureListKind = nid("Measure list kind (IkeFoundation)");
        long statementSetKind = nid("Statement set kind (IkeFoundation)");
        long unary = nid("Unary (IkeFoundation)");
        long measureAggregate = nid("Measure aggregate (IkeFoundation)");
        long statementOperator = nid("Statement operator (IkeFoundation)");
        assertTrue(KINDS.contains(measureListKind), "Measure list is an operand kind");
        assertTrue(latestIsAParents(measureAggregate).contains(nid("Measure operator (IkeFoundation)")),
                "Measure aggregate is a measure operator");
        Map<String, String> functions = Map.of(
                "Measure count", "Count", "Measure sum", "Sum", "Measure least", "Min",
                "Measure greatest", "Max", "Measure mean", "Avg", "Measure median", "Median");
        for (Map.Entry<String, String> aggregate : functions.entrySet()) {
            long aggregateNid = nid(aggregate.getKey() + " (IkeFoundation)");
            long[] denotation = DENOTATIONS.get(aggregateNid);
            assertNotNull(denotation, "Untyped " + aggregate.getKey());
            assertEquals(measureListKind, denotation[0], aggregate.getKey() + " takes a measure list");
            assertEquals(measureKind, denotation[1], aggregate.getKey() + " yields a measure");
            assertEquals(unary, denotation[2], aggregate.getKey() + " is unary");
            assertTrue(latestIsAParents(aggregateNid).contains(measureAggregate), aggregate.getKey() + " is an aggregate");
            assertEquals(aggregateNid, only(cqlNid, aggregate.getValue()));
            assertEquals(functionNameNid, ROLES.get(cqlNid).get(aggregate.getValue()),
                    aggregate.getValue() + " binds as a function name");
        }
        long[] projection = DENOTATIONS.get(nid("Measure projection (IkeFoundation)"));
        assertNotNull(projection, "Untyped Measure projection");
        assertEquals(statementSetKind, projection[0], "Measure projection takes a statement set");
        assertEquals(measureListKind, projection[1], "Measure projection yields a measure list");
        for (String selection : List.of("Least selection", "Greatest selection", "Measure projection")) {
            long selectionNid = nid(selection + " (IkeFoundation)");
            assertTrue(latestIsAParents(selectionNid).contains(statementOperator), selection + " is a statement operator");
        }
        for (String selection : List.of("Least selection", "Greatest selection")) {
            long[] denotation = DENOTATIONS.get(nid(selection + " (IkeFoundation)"));
            assertNotNull(denotation, "Untyped " + selection);
            assertEquals(statementSetKind, denotation[0], selection + " takes a statement set");
            assertEquals(statementSetKind, denotation[1], selection + " yields a statement set");
        }
    }

    // ── Timing relations: the reading rule, the equivalences, the whole unit ──

    @Test
    @DisplayName("The timing bindings name the inclusive comparisons and Measure within, in names two constructs of different kinds, Measure whole unit is a measure operator, and before and after claim their equivalences")
    void timingBindingsEquivalencesAndWholeUnit() {
        long lessThanOrEqual = nid("Less than or equal to (SOLOR)");
        long greaterThanOrEqual = nid("Greater than or equal to (SOLOR)");
        long within = nid("Measure within (IkeFoundation)");
        assertEquals(lessThanOrEqual, only(cqlNid, "on or before"));
        assertEquals(lessThanOrEqual, only(cqlNid, "before or on"));
        assertEquals(greaterThanOrEqual, only(cqlNid, "on or after"));
        assertEquals(greaterThanOrEqual, only(cqlNid, "after or on"));
        assertEquals(within, only(cqlNid, "within"));
        assertEquals(nid("Measure subtraction (IkeFoundation)"), only(cqlNid, "difference between"));
        List<Long> in = KEYWORDS.get(cqlNid).get("in");
        assertNotNull(in, "CQL's in is bound");
        assertEquals(Set.of(nid("Concept set membership (IkeFoundation)"), within), new HashSet<>(in),
                "CQL's in names concept set membership and Measure within, one keyword on two kinds");
        long wholeUnit = nid("Measure whole unit (IkeFoundation)");
        long measureKind = nid("Measure kind (IkeFoundation)");
        long[] denotation = DENOTATIONS.get(wholeUnit);
        assertNotNull(denotation, "Untyped Measure whole unit");
        assertEquals(measureKind, denotation[0], "Measure whole unit takes a measure");
        assertEquals(measureKind, denotation[1], "Measure whole unit yields a measure");
        assertEquals(nid("Unary (IkeFoundation)"), denotation[2], "Measure whole unit is unary");
        assertTrue(latestIsAParents(wholeUnit).contains(nid("Measure operator (IkeFoundation)")),
                "Measure whole unit is a measure operator");
        assertEquals(wholeUnit, only(cqlNid, "date from"));
        long[] before = RELATIONS.get(nid("Measure before (IkeFoundation)"));
        assertNotNull(before, "Measure before claims a relation");
        assertEquals(nid("Less than (SOLOR)"), before[0], "Measure before relates to Less than");
        assertEquals(logicalEquivalenceNid, before[1], "Measure before claims logical equivalence");
        long[] after = RELATIONS.get(nid("Measure after (IkeFoundation)"));
        assertNotNull(after, "Measure after claims a relation");
        assertEquals(nid("Greater than (SOLOR)"), after[0], "Measure after relates to Greater than");
        assertEquals(logicalEquivalenceNid, after[1], "Measure after claims logical equivalence");
    }

    @Test
    @DisplayName("Obligation: Measure before decides as Less than and Measure after as Greater than on every ordering of the four ends with every combination of included and excluded ends")
    void beforeIsLessThanOnEveryEndOrdering() {
        long tried = 0;
        for (int lowerA = 0; lowerA <= 3; lowerA++) {
            for (int upperA = lowerA; upperA <= 3; upperA++) {
                for (int lowerB = 0; lowerB <= 3; lowerB++) {
                    for (int upperB = lowerB; upperB <= 3; upperB++) {
                        for (int inclusivity = 0; inclusivity < 16; inclusivity++) {
                            boolean includeLowerA = (inclusivity & 1) != 0;
                            boolean includeUpperA = (inclusivity & 2) != 0;
                            boolean includeLowerB = (inclusivity & 4) != 0;
                            boolean includeUpperB = (inclusivity & 8) != 0;
                            List<Double> valuesA = valuesAllowed(lowerA, upperA, includeLowerA, includeUpperA);
                            List<Double> valuesB = valuesAllowed(lowerB, upperB, includeLowerB, includeUpperB);
                            if (valuesA.isEmpty() || valuesB.isEmpty()) {
                                continue;
                            }
                            String where = " for " + lowerA + ".." + upperA + " and " + lowerB + ".." + upperB
                                    + " with inclusivity " + inclusivity;
                            assertEquals(quantifiedLessThan(valuesA, valuesB),
                                    boundsBefore(lowerA, upperA, includeUpperA, lowerB, upperB, includeLowerB),
                                    "Measure before differs from Less than" + where);
                            assertEquals(quantifiedLessThan(valuesB, valuesA),
                                    boundsBefore(lowerB, upperB, includeUpperB, lowerA, upperA, includeLowerA),
                                    "Measure after differs from Greater than" + where);
                            tried++;
                        }
                    }
                }
            }
        }
        assertTrue(tried > 500, "Every ordering was tried: " + tried);
    }

    /**
     * The values a range allows, at quarter-unit steps, honouring the inclusivity of each end.
     * Quarter steps leave every open unit interval three interior points, so a mixed answer
     * is always visible; half steps left one, and (0, 1) against (0, 1) looked decided.
     */
    private static List<Double> valuesAllowed(int lower, int upper, boolean includeLower, boolean includeUpper) {
        List<Double> values = new ArrayList<>();
        for (double value = lower; value <= upper; value += 0.25) {
            if (value == lower && !includeLower) {
                continue;
            }
            if (value == upper && !includeUpper) {
                continue;
            }
            values.add(value);
        }
        return values;
    }

    /** Less than as the reading rule states it: yes for every pair, no for every pair, or mixed. */
    private static String quantifiedLessThan(List<Double> valuesA, List<Double> valuesB) {
        boolean all = true;
        boolean none = true;
        for (double a : valuesA) {
            for (double b : valuesB) {
                if (a < b) {
                    none = false;
                } else {
                    all = false;
                }
            }
        }
        return all ? "Present" : none ? "Absent" : "Indeterminate";
    }

    /** Measure before as its definition states it, with the inclusivity of the touching ends. */
    private static String boundsBefore(int lowerA, int upperA, boolean includeUpperA,
                                       int lowerB, int upperB, boolean includeLowerB) {
        boolean present = upperA < lowerB || (upperA == lowerB && !(includeUpperA && includeLowerB));
        boolean absent = lowerA >= upperB;
        return present ? "Present" : absent ? "Absent" : "Indeterminate";
    }

    // ── Time: units, scales, the calendar, and the readings ─────────────

    @Test
    @DisplayName("Each unit keyword, singular and plural, names one unit of time; the scales, the calendar, the readings, and the zones have their parents")
    void unitsScalesCalendarAndReadings() {
        long unitOfTime = nid("Unit of time (IkeFoundation)");
        Map<String, String> plurals = Map.of("millisecond", "milliseconds", "second", "seconds",
                "minute", "minutes", "hour", "hours", "day", "days", "week", "weeks",
                "month", "months", "year", "years");
        for (Map.Entry<String, String> unit : plurals.entrySet()) {
            String name = Character.toUpperCase(unit.getKey().charAt(0)) + unit.getKey().substring(1);
            long unitNid = nid(name + " (IkeFoundation)");
            assertEquals(unitNid, only(cqlNid, unit.getKey()), unit.getKey() + " names " + name);
            assertEquals(unitNid, only(cqlNid, unit.getValue()), unit.getValue() + " names " + name);
            assertEquals(unitKeywordNid, ROLES.get(cqlNid).get(unit.getKey()), unit.getKey() + " is a unit keyword");
            assertEquals(unitKeywordNid, ROLES.get(cqlNid).get(unit.getValue()), unit.getValue() + " is a unit keyword");
            assertTrue(latestIsAParents(unitNid).contains(unitOfTime), name + " is a unit of time");
        }
        long timeScale = nid("Time scale (IkeFoundation)");
        for (String scale : List.of("Unix epoch milliseconds", "Unix epoch seconds", "Gregorian calendar date")) {
            assertTrue(latestIsAParents(nid(scale + " (IkeFoundation)")).contains(timeScale), scale + " is a time scale");
        }
        long timeReading = nid("Time reading (IkeFoundation)");
        for (String reading : List.of("Instant", "Period")) {
            assertTrue(latestIsAParents(nid(reading + " (IkeFoundation)")).contains(timeReading), reading + " is a time reading");
        }
        assertTrue(latestIsAParents(nid("Gregorian calendar (IkeFoundation)"))
                .contains(nid("Expression language model (IkeFoundation)")),
                "The Gregorian calendar is a concept of the set, under the model root");
        assertTrue(latestIsAParents(nid("Time zone (IkeFoundation)"))
                .contains(nid("Expression language model (IkeFoundation)")),
                "Time zone is a concept of the set, under the model root");
        assertTrue(latestIsAParents(nid("UTC offset (IkeFoundation)")).contains(nid("Time zone (IkeFoundation)")),
                "UTC offset is a time zone whose offset never changes");
    }

    // ── Days covered: the list operators and the two spans ───────────────

    @Test
    @DisplayName("Merge and split take a measure list and yield one, the two spans take two measures and yield a period, and collapse and expand name the list operators")
    void daysCoveredOperatorsAreTyped() {
        long measureKind = nid("Measure kind (IkeFoundation)");
        long measureListKind = nid("Measure list kind (IkeFoundation)");
        long unary = nid("Unary (IkeFoundation)");
        long binary = nid("Binary (IkeFoundation)");
        long measureListOperator = nid("Measure list operator (IkeFoundation)");
        long measureOperator = nid("Measure operator (IkeFoundation)");
        for (String operator : List.of("Measure list merge", "Measure list split")) {
            long operatorNid = nid(operator + " (IkeFoundation)");
            long[] denotation = DENOTATIONS.get(operatorNid);
            assertNotNull(denotation, "Untyped " + operator);
            assertEquals(measureListKind, denotation[0], operator + " takes a measure list");
            assertEquals(measureListKind, denotation[1], operator + " yields a measure list");
            assertEquals(unary, denotation[2], operator + " is unary");
            assertTrue(latestIsAParents(operatorNid).contains(measureListOperator), operator + " is a measure list operator");
        }
        for (String span : List.of("Measure outer span", "Measure inner span")) {
            long spanNid = nid(span + " (IkeFoundation)");
            long[] denotation = DENOTATIONS.get(spanNid);
            assertNotNull(denotation, "Untyped " + span);
            assertEquals(measureKind, denotation[0], span + " takes measures");
            assertEquals(measureKind, denotation[1], span + " yields a measure");
            assertEquals(binary, denotation[2], span + " is binary");
            assertTrue(latestIsAParents(spanNid).contains(measureOperator), span + " is a measure operator");
        }
        assertEquals(nid("Measure list merge (IkeFoundation)"), only(cqlNid, "collapse"));
        assertEquals(nid("Measure list split (IkeFoundation)"), only(cqlNid, "expand"));
    }

    // ── ECL's remainder ──────────────────────────────────────────────────

    @Test
    @DisplayName("ECL's comparisons name the comparison operators, < and > being one keyword on two kinds, and its four remaining constructs are typed, bound, and related as claimed")
    void eclRemainderIsTypedAndBound() {
        long conceptKind = nid("Concept kind (IkeFoundation)");
        long conceptSetKind = nid("Concept set kind (IkeFoundation)");
        long measureKind = nid("Measure kind (IkeFoundation)");
        long unary = nid("Unary (IkeFoundation)");
        assertEquals(nid("Less than or equal to (SOLOR)"), only(eclNid, "<="));
        assertEquals(nid("Greater than or equal to (SOLOR)"), only(eclNid, ">="));
        assertEquals(nid("Equal to (SOLOR)"), only(eclNid, "="));
        for (String[] overload : new String[][] {{"<", "Descendant of (IkeFoundation)", "Less than (SOLOR)"},
                {">", "Ancestor of (IkeFoundation)", "Greater than (SOLOR)"}}) {
            List<Long> named = KEYWORDS.get(eclNid).get(overload[0]);
            assertEquals(Set.of(nid(overload[1]), nid(overload[2])), new HashSet<>(named),
                    "ECL's " + overload[0] + " names a hierarchy operator on a concept and a comparison on a value");
            assertEquals(conceptKind, DENOTATIONS.get(nid(overload[1]))[0]);
            assertEquals(measureKind, DENOTATIONS.get(nid(overload[2]))[0]);
        }
        Map<String, String> spellings = Map.of("Attribute group refinement", "{ }",
                "Attribute count refinement", "[ ]", "Attribute value projection", ".",
                "Concept set history extension", "+HISTORY");
        for (Map.Entry<String, String> construct : spellings.entrySet()) {
            long constructNid = nid(construct.getKey() + " (IkeFoundation)");
            long[] denotation = DENOTATIONS.get(constructNid);
            assertNotNull(denotation, "Untyped " + construct.getKey());
            assertEquals(conceptSetKind, denotation[0], construct.getKey() + " takes a concept set");
            assertEquals(conceptSetKind, denotation[1], construct.getKey() + " yields a concept set");
            assertEquals(unary, denotation[2], construct.getKey() + " is unary");
            assertTrue(latestIsAParents(constructNid).contains(EntityProxy.Concept.make("Taxonomy operator (SOLOR)", PublicIds.of("e9252365-7a43-57ea-bf94-3f23bab4ef99")).nid()),
                    construct.getKey() + " is a taxonomy operator");
            assertEquals(constructNid, only(eclNid, construct.getValue()));
        }
        long history = nid("Concept set history extension (IkeFoundation)");
        for (String profile : List.of("+HISTORY-MIN", "+HISTORY-MOD", "+HISTORY-MAX")) {
            assertEquals(history, only(eclNid, profile), profile + " is a spelling of the history extension");
        }
        long[] group = RELATIONS.get(nid("Attribute group refinement (IkeFoundation)"));
        assertNotNull(group, "Attribute group refinement claims a relation");
        assertEquals(nid("Existential restriction"), group[0]);
        assertEquals(definitionalExtensionNid, group[1]);
        for (String distinct : List.of("Attribute count refinement", "Attribute value projection",
                "Concept set history extension")) {
            assertNull(RELATIONS.get(nid(distinct + " (IkeFoundation)")), distinct + " claims no relation");
        }
    }

    // ── Conditionals under indeterminacy ─────────────────────────────────

    @Test
    @DisplayName("Conditional is typed at the root and variadic, if and case name it, the two new connectives claim their definitional extensions, and is null, is true, and is false are spellings of Equal to")
    void conditionalAndNewConnectives() {
        long conditional = nid("Conditional (IkeFoundation)");
        long[] denotation = DENOTATIONS.get(conditional);
        assertNotNull(denotation, "Untyped Conditional");
        assertEquals(operandKindRootNid, denotation[0], "Conditional takes any kind");
        assertEquals(operandKindRootNid, denotation[1], "Conditional yields the branches' kind");
        assertEquals(nid("Variadic (IkeFoundation)"), denotation[2], "Conditional is variadic");
        assertEquals(conditional, only(cqlNid, "if"));
        assertEquals(conditional, only(cqlNid, "case"));
        long[] implication = RELATIONS.get(nid("Presence implication (IkeFoundation)"));
        assertNotNull(implication, "Presence implication claims a relation");
        assertEquals(nid("Presence OR (IkeFoundation)"), implication[0]);
        assertEquals(definitionalExtensionNid, implication[1]);
        long[] exclusiveOr = RELATIONS.get(nid("Presence exclusive OR (IkeFoundation)"));
        assertNotNull(exclusiveOr, "Presence exclusive OR claims a relation");
        assertEquals(nid("Presence AND (IkeFoundation)"), exclusiveOr[0]);
        assertEquals(definitionalExtensionNid, exclusiveOr[1]);
        long equalTo = nid("Equal to (SOLOR)");
        for (String spelling : List.of("is null", "is true", "is false")) {
            assertEquals(equalTo, only(cqlNid, spelling), spelling + " is a spelling of Equal to");
        }
    }

    // ── Correlation between statement sets ───────────────────────────────

    @Test
    @DisplayName("Correlation constraint is a criterion on one statement yielding a presence value, with names it, and without is a spelling of Set difference")
    void correlationConstraintIsACriterion() {
        long correlation = nid("Correlation constraint (IkeFoundation)");
        long[] denotation = DENOTATIONS.get(correlation);
        assertNotNull(denotation, "Untyped Correlation constraint");
        assertEquals(nid("Statement kind (IkeFoundation)"), denotation[0], "Correlation constraint tests a statement");
        assertEquals(presenceMeasureKindNid, denotation[1], "Correlation constraint yields a presence value");
        assertEquals(nid("Unary (IkeFoundation)"), denotation[2], "Correlation constraint is unary");
        assertTrue(latestIsAParents(correlation).contains(nid("Criterion (IkeFoundation)")),
                "Correlation constraint is a criterion");
        assertEquals(correlation, only(cqlNid, "with"));
        assertEquals(nid("Set difference (IkeFoundation)"), only(cqlNid, "without"));
    }

    // ── CQL's declarations ───────────────────────────────────────────────

    @Test
    @DisplayName("valueset names Member of reference set, code and concept name Concept kind, all as declaration keywords")
    void declarationsNameWhatTheDeclaredThingIs() {
        assertEquals(nid("Member of reference set (IkeFoundation)"), only(cqlNid, "valueset"));
        assertEquals(nid("Concept kind (IkeFoundation)"), only(cqlNid, "code"));
        assertEquals(nid("Concept kind (IkeFoundation)"), only(cqlNid, "concept"));
        for (String declaration : List.of("valueset", "code", "concept")) {
            assertEquals(declarationKeywordNid, ROLES.get(cqlNid).get(declaration),
                    declaration + " binds as a declaration keyword");
        }
        assertEquals(typeKeywordNid, ROLES.get(cqlNid).get("Code"), "Code, capitalised, is still the type keyword");
    }

    // ── Conversion between measure semantics ─────────────────────────────

    @Test
    @DisplayName("Measure conversion takes a measure and yields a measure, is a measure operator definable from Measure multiplication, and convert names it")
    void measureConversionIsTypedAndRelated() {
        long conversion = nid("Measure conversion (IkeFoundation)");
        long measureKind = nid("Measure kind (IkeFoundation)");
        long[] denotation = DENOTATIONS.get(conversion);
        assertNotNull(denotation, "Untyped Measure conversion");
        assertEquals(measureKind, denotation[0], "Measure conversion takes a measure");
        assertEquals(measureKind, denotation[1], "Measure conversion yields a measure");
        assertEquals(nid("Unary (IkeFoundation)"), denotation[2], "Measure conversion is unary");
        assertTrue(latestIsAParents(conversion).contains(nid("Measure operator (IkeFoundation)")),
                "Measure conversion is a measure operator");
        long[] relation = RELATIONS.get(conversion);
        assertNotNull(relation, "Measure conversion claims a relation");
        assertEquals(nid("Measure multiplication (IkeFoundation)"), relation[0]);
        assertEquals(definitionalExtensionNid, relation[1]);
        assertEquals(conversion, only(cqlNid, "convert"));
    }

    // ── AllTrue and AnyTrue: the presence aggregates and their closed-world readings ──

    @Test
    @DisplayName("The presence aggregates take a measure list and yield a presence value, the closed-world ones conservatively extend them, and AllTrue and AnyTrue name the closed-world ones as function names")
    void presenceAggregatesAndClosedWorldReadings() {
        long measureListKind = nid("Measure list kind (IkeFoundation)");
        long measureAggregate = nid("Measure aggregate (IkeFoundation)");
        for (String aggregate : List.of("Measure all present", "Measure any present",
                "Closed-world all present", "Closed-world any present")) {
            long aggregateNid = nid(aggregate + " (IkeFoundation)");
            long[] denotation = DENOTATIONS.get(aggregateNid);
            assertNotNull(denotation, "Untyped " + aggregate);
            assertEquals(measureListKind, denotation[0], aggregate + " takes a measure list");
            assertEquals(presenceMeasureKindNid, denotation[1], aggregate + " yields a presence value");
            assertTrue(latestIsAParents(aggregateNid).contains(measureAggregate), aggregate + " is an aggregate");
        }
        long[] all = RELATIONS.get(nid("Closed-world all present (IkeFoundation)"));
        assertNotNull(all, "Closed-world all present claims a relation");
        assertEquals(nid("Measure all present (IkeFoundation)"), all[0]);
        assertEquals(conservativeExtensionNid, all[1]);
        long[] any = RELATIONS.get(nid("Closed-world any present (IkeFoundation)"));
        assertNotNull(any, "Closed-world any present claims a relation");
        assertEquals(nid("Measure any present (IkeFoundation)"), any[0]);
        assertEquals(conservativeExtensionNid, any[1]);
        assertEquals(nid("Closed-world all present (IkeFoundation)"), only(cqlNid, "AllTrue"));
        assertEquals(nid("Closed-world any present (IkeFoundation)"), only(cqlNid, "AnyTrue"));
        assertEquals(functionNameNid, ROLES.get(cqlNid).get("AllTrue"), "AllTrue binds as a function name");
        assertEquals(nid("Closed-world existence (IkeFoundation)"), only(cqlNid, "exists"),
                "exists names the renamed closed-world existence");
    }

    // ── Reference-set member fields ──────────────────────────────────────

    @Test
    @DisplayName("Member field constraint and Member field projection take a reference set and yield a concept set, are taxonomy operators, claim no relation, and ECL's member syntax names them")
    void memberFieldsAreTypedAndBound() {
        long conceptKind = nid("Concept kind (IkeFoundation)");
        long conceptSetKind = nid("Concept set kind (IkeFoundation)");
        Map<String, String> spellings = Map.of("Member field constraint", "{{ M }}", "Member field projection", "^ [ ]");
        for (Map.Entry<String, String> construct : spellings.entrySet()) {
            long constructNid = nid(construct.getKey() + " (IkeFoundation)");
            long[] denotation = DENOTATIONS.get(constructNid);
            assertNotNull(denotation, "Untyped " + construct.getKey());
            assertEquals(conceptKind, denotation[0], construct.getKey() + " takes a reference set");
            assertEquals(conceptSetKind, denotation[1], construct.getKey() + " yields a concept set");
            assertTrue(latestIsAParents(constructNid).contains(EntityProxy.Concept.make("Taxonomy operator (SOLOR)", PublicIds.of("e9252365-7a43-57ea-bf94-3f23bab4ef99")).nid()),
                    construct.getKey() + " is a taxonomy operator");
            assertNull(RELATIONS.get(constructNid), construct.getKey() + " claims no relation");
            assertEquals(constructNid, only(eclNid, construct.getValue()));
        }
    }

    // ── ECL 2.3 and the concept set specification tree ───────────────────

    @Test
    @DisplayName("ECL 2.3's remaining operators are typed and bound: one level of the hierarchy takes a concept, the top, the bottom, the containing reference sets and the three filters take a concept set, and Any concept takes nothing")
    void eclVersionTwoPointThreeIsTypedAndBound() {
        long conceptKind = nid("Concept kind (IkeFoundation)");
        long conceptSetKind = nid("Concept set kind (IkeFoundation)");
        long unary = nid("Unary (IkeFoundation)");
        long taxonomyOperator = EntityProxy.Concept.make("Taxonomy operator (SOLOR)",
                PublicIds.of("e9252365-7a43-57ea-bf94-3f23bab4ef99")).nid();
        Map<String, String> onAConcept = Map.of("Child of", "<!", "Child or self of", "<<!",
                "Parent of", ">!", "Parent or self of", ">>!");
        Map<String, String> onAConceptSet = Map.of("Top of concept set", "!!>", "Bottom of concept set", "!!<",
                "Reference set containing any of", "^R", "Concept status filter", "{{ C active }}",
                "Concept module filter", "{{ C moduleId }}", "Concept time filter", "{{ C effectiveTime }}");
        Map<String, String> spellings = new HashMap<>(onAConcept);
        spellings.putAll(onAConceptSet);
        for (Map.Entry<String, String> construct : spellings.entrySet()) {
            long constructNid = nid(construct.getKey() + " (IkeFoundation)");
            long[] denotation = DENOTATIONS.get(constructNid);
            assertNotNull(denotation, "Untyped " + construct.getKey());
            assertEquals(onAConcept.containsKey(construct.getKey()) ? conceptKind : conceptSetKind, denotation[0],
                    "What " + construct.getKey() + " takes");
            assertEquals(conceptSetKind, denotation[1], construct.getKey() + " yields a concept set");
            assertEquals(unary, denotation[2], construct.getKey() + " is unary");
            assertTrue(latestIsAParents(constructNid).contains(taxonomyOperator),
                    construct.getKey() + " is a taxonomy operator");
            assertNull(RELATIONS.get(constructNid), construct.getKey() + " claims no relation");
            assertEquals(constructNid, only(eclNid, construct.getValue()));
        }
        long anyConcept = nid("Any concept (IkeFoundation)");
        long[] any = DENOTATIONS.get(anyConcept);
        assertNotNull(any, "Untyped Any concept");
        assertEquals(operandKindRootNid, any[0], "Any concept takes nothing, typed at the root");
        assertEquals(conceptSetKind, any[1], "Any concept yields a concept set");
        assertEquals(nid("Nullary (IkeFoundation)"), any[2], "Any concept is nullary");
        assertEquals(anyConcept, only(eclNid, "*"));
        assertEquals(nid("Measure multiplication (IkeFoundation)"), only(cqlNid, "*"),
                "CQL's asterisk stays multiplication; the two logics do not share the spelling's meaning");
        long[] immediateChild = RELATIONS.get(nid("Immediate child field constraint (IkeFoundation)"));
        assertNotNull(immediateChild, "The immediate child field constraint claims its relation");
        assertEquals(nid("Child of (IkeFoundation)"), immediateChild[0]);
        assertEquals(logicalEquivalenceNid, immediateChild[1]);
    }

    @Test
    @DisplayName("Every meaning a vertex of a concept set specification may have is a construct with a spelling in ECL's form that yields a concept set, or the tree's own part, which no logic spells")
    void everyConceptSetSpecificationVertexMeaningIsBoundOrOwn() {
        long conceptSetKind = nid("Concept set kind (IkeFoundation)");
        // Set AND, Set OR and Set difference are typed on sets of any kind: over concept
        // sets they yield a concept set, the kind of the members coming from the operands.
        long setKind = nid("Set kind (IkeFoundation)");
        Set<Long> namedByEcl = new HashSet<>();
        KEYWORDS.get(eclNid).values().forEach(namedByEcl::addAll);
        Set<Long> namedByAnyLogic = new HashSet<>();
        KEYWORDS.values().forEach(roster -> roster.values().forEach(namedByAnyLogic::addAll));

        for (String bound : ConceptSetSpecificationSet.BOUND_VERTEX_MEANINGS) {
            long meaning = nid(bound);
            assertTrue(namedByEcl.contains(meaning), bound + " has no ECL spelling");
            long[] denotation = DENOTATIONS.get(meaning);
            assertNotNull(denotation, "Untyped vertex meaning " + bound);
            assertTrue(denotation[1] == conceptSetKind || denotation[1] == setKind,
                    bound + " yields neither a concept set nor a set of what its operands are: " + fqn(denotation[1]));
        }
        for (String own : ConceptSetSpecificationSet.OWN_VERTEX_MEANINGS) {
            assertFalse(namedByAnyLogic.contains(nid(own)), own + " is the tree's own part, and a logic spells it");
        }
        assertFalse(namedByAnyLogic.contains(KernelConcept.CONCEPT_REFERENCE.nid()),
                "Concept reference is the kernel's leaf, and a logic spells it");
        Set<String> all = new HashSet<>(ConceptSetSpecificationSet.VERTEX_MEANINGS);
        assertEquals(ConceptSetSpecificationSet.VERTEX_MEANINGS.size(), all.size(), "A vertex meaning is listed twice");
        assertEquals(ConceptSetSpecificationSet.BOUND_VERTEX_MEANINGS.size()
                        + ConceptSetSpecificationSet.OWN_VERTEX_MEANINGS.size(), all.size(),
                "The vertex meanings are the bound constructs and the tree's own parts, and nothing else");

        // The path filter is ours: typed like the three filters ECL has, and spelled in their form
        // (IKE-Network/ike-issues#1468, row EX6).
        long pathFilter = nid("Concept path filter (IkeFoundation)");
        long[] path = DENOTATIONS.get(pathFilter);
        assertNotNull(path, "Untyped Concept path filter");
        assertEquals(conceptSetKind, path[0], "Concept path filter takes a concept set");
        assertEquals(conceptSetKind, path[1], "Concept path filter yields a concept set");

        // Every ECL operator that yields a concept set is a vertex meaning, the two member
        // field constructs excepted: the tree does not have them yet.
        Set<Long> meanings = new HashSet<>();
        ConceptSetSpecificationSet.BOUND_VERTEX_MEANINGS.forEach(bound -> meanings.add(nid(bound)));
        Set<Long> notYetInTheTree = Set.of(nid("Member field constraint (IkeFoundation)"),
                nid("Member field projection (IkeFoundation)"));
        for (long named : namedByEcl) {
            long[] denotation = DENOTATIONS.get(named);
            if (denotation != null && (denotation[1] == conceptSetKind || denotation[1] == setKind)
                    && !notYetInTheTree.contains(named)) {
                assertTrue(meanings.contains(named), fqn(named) + " is an ECL construct no vertex can mean");
            }
        }
    }

    @Test
    @DisplayName("The concept set specification pattern has one field, a tree, and the three property keys and three history profiles are where the adaptor layer looks for them")
    void conceptSetSpecificationPatternHasOneTree() {
        Latest<PatternEntityVersion> latest =
                calculator.latest(set.patternRef(ConceptSetSpecificationSet.CONCEPT_SET_SPECIFICATION_PATTERN).nid());
        assertTrue(latest.isPresent(), "The concept set specification pattern has a latest version");
        List<FieldDefinitionForEntity> fields = new ArrayList<>();
        latest.get().fieldDefinitions().forEach(fields::add);
        assertEquals(1, fields.size(), "One field");
        assertEquals(nid("Concept set specification tree (IkeFoundation)"), fields.get(0).meaningNid());
        assertEquals(nid("Concept set specification structure (IkeFoundation)"), fields.get(0).purposeNid());
        assertEquals(KernelConcept.DITREE_FIELD.nid(), fields.get(0).dataTypeNid());
        assertEquals(nid("Concept set specification (IkeFoundation)"), latest.get().semanticMeaningNid());

        long property = nid("Concept set specification property (IkeFoundation)");
        for (String key : List.of("Least count", "Greatest count", "History profile")) {
            assertTrue(latestIsAParents(nid(key + " (IkeFoundation)")).contains(property),
                    key + " is a property key of the tree");
        }
        long profile = nid("History profile value (IkeFoundation)");
        for (String value : List.of("Minimum", "Moderate", "Maximum")) {
            assertTrue(latestIsAParents(nid(value + " history profile (IkeFoundation)")).contains(profile),
                    value + " history profile is a history profile value");
        }
    }

    // ── Obligation: CQL's Boolean semantics are bounds arithmetic ───────

    /** A presence measure as bounds. */
    private record Bounds(int lower, int upper) {
    }

    private static Bounds boundsOf(long literalNid) {
        long[] literal = LITERALS.get(literalNid);
        assertNotNull(literal, "No literal denotation for " + fqn(literalNid));
        assertEquals(presenceMeasureKindNid, literal[0], fqn(literalNid) + " is not a presence literal");
        return new Bounds(Math.toIntExact(literal[1]), Math.toIntExact(literal[2]));
    }

    private static Bounds presenceAnd(Bounds a, Bounds b) {
        return new Bounds(Math.min(a.lower(), b.lower()), Math.min(a.upper(), b.upper()));
    }

    private static Bounds presenceOr(Bounds a, Bounds b) {
        return new Bounds(Math.max(a.lower(), b.lower()), Math.max(a.upper(), b.upper()));
    }

    private static Bounds presenceNot(Bounds a) {
        return new Bounds(1 - a.upper(), 1 - a.lower());
    }

    /** Presence implication as its definition states it: NOT of the first, OR the second. */
    private static Bounds presenceImplies(Bounds a, Bounds b) {
        return presenceOr(presenceNot(a), b);
    }

    /** Presence exclusive OR as its definition states it: OR of the two, AND NOT of their AND. */
    private static Bounds presenceXor(Bounds a, Bounds b) {
        return presenceAnd(presenceOr(a, b), presenceNot(presenceAnd(a, b)));
    }

    /**
     * CQL's specified three-valued tables, as the external reference: null propagates
     * unless the other operand decides the result. Encoded here from the specification,
     * independently of the bounds definitions above.
     */
    private static String cqlAnd(String a, String b) {
        if ("false".equals(a) || "false".equals(b)) {
            return "false";
        }
        if ("true".equals(a) && "true".equals(b)) {
            return "true";
        }
        return "null";
    }

    private static String cqlOr(String a, String b) {
        if ("true".equals(a) || "true".equals(b)) {
            return "true";
        }
        if ("false".equals(a) && "false".equals(b)) {
            return "false";
        }
        return "null";
    }

    private static String cqlNot(String a) {
        return switch (a) {
            case "true" -> "false";
            case "false" -> "true";
            default -> "null";
        };
    }

    private static String cqlImplies(String a, String b) {
        if ("false".equals(a) || "true".equals(b)) {
            return "true";
        }
        if ("true".equals(a) && "false".equals(b)) {
            return "false";
        }
        return "null";
    }

    private static String cqlXor(String a, String b) {
        if ("null".equals(a) || "null".equals(b)) {
            return "null";
        }
        return a.equals(b) ? "false" : "true";
    }

    @Test
    @DisplayName("CQL's Boolean tables, and, or, not, implies, and xor, are bounds arithmetic on the presence literals the set declares")
    void cqlBooleanSemanticsAreBoundsArithmetic() {
        List<String> literals = List.of("true", "false", "null");
        Map<String, Bounds> bounds = new HashMap<>();
        for (String literal : literals) {
            bounds.put(literal, boundsOf(only(cqlNid, literal)));
        }
        assertEquals(new Bounds(1, 1), bounds.get("true"));
        assertEquals(new Bounds(0, 0), bounds.get("false"));
        assertEquals(new Bounds(0, 1), bounds.get("null"));

        assertEquals(nid("Presence AND (IkeFoundation)"), only(cqlNid, "and"));
        assertEquals(nid("Presence OR (IkeFoundation)"), only(cqlNid, "or"));
        assertEquals(nid("Presence NOT (IkeFoundation)"), only(cqlNid, "not"));
        assertEquals(nid("Presence implication (IkeFoundation)"), only(cqlNid, "implies"));
        assertEquals(nid("Presence exclusive OR (IkeFoundation)"), only(cqlNid, "xor"));

        int rows = 0;
        for (String a : literals) {
            for (String b : literals) {
                assertEquals(bounds.get(cqlAnd(a, b)), presenceAnd(bounds.get(a), bounds.get(b)),
                        "and(" + a + ", " + b + ")");
                assertEquals(bounds.get(cqlOr(a, b)), presenceOr(bounds.get(a), bounds.get(b)),
                        "or(" + a + ", " + b + ")");
                assertEquals(bounds.get(cqlImplies(a, b)), presenceImplies(bounds.get(a), bounds.get(b)),
                        "implies(" + a + ", " + b + ")");
                assertEquals(bounds.get(cqlXor(a, b)), presenceXor(bounds.get(a), bounds.get(b)),
                        "xor(" + a + ", " + b + ")");
                rows++;
            }
            assertEquals(bounds.get(cqlNot(a)), presenceNot(bounds.get(a)), "not(" + a + ")");
        }
        assertEquals(9, rows, "The obligation is nine rows per binary connective");
    }
    // ── Block notation (IKE-Network/ike-issues#1468, rows BN1 to BN9) ────

    @Test
    @DisplayName("A word of block notation names what its role says: a block style names the meaning of one pattern, and any other word names a concept some kind of block reads")
    void blockNotationWordsNameWhatTheirRoleSays() {
        long style = nid(BlockNotationSet.Role.STYLE.fqn());
        Set<Long> lineRoles = Set.of(nid(BlockNotationSet.Role.FIELD.fqn()), nid(BlockNotationSet.Role.OUTLINE.fqn()),
                nid(BlockNotationSet.Role.JOINING.fqn()), nid(BlockNotationSet.Role.QUALIFIER.fqn()));
        Set<Long> read = new HashSet<>();
        BLOCK_WORDS.values().forEach(read::addAll);
        Set<Long> styled = new HashSet<>();
        for (NotationWord word : NOTATION_WORDS) {
            String where = "'" + word.word() + "' on " + fqn(word.conceptNid());
            if (word.roleNid() == style) {
                List<Long> patterns = PATTERNS_BY_MEANING.get(word.conceptNid());
                assertNotNull(patterns, where + " is a block style, and its concept is the meaning of no pattern");
                assertEquals(1, patterns.size(), where + " is a block style, and its concept is the meaning of more than one pattern");
                assertNotNull(BLOCK_WORDS.get(word.conceptNid()), where + " is a block style with no words");
                styled.add(word.conceptNid());
            } else {
                assertTrue(lineRoles.contains(word.roleNid()), where + " has a role that is not block notation's: " + fqn(word.roleNid()));
                assertTrue(read.contains(word.conceptNid()), where + " is read by no kind of block");
            }
        }
        assertEquals(BLOCK_WORDS.keySet(), styled, "Every kind of block that has words has a block style");
        assertEquals(BlockNotationSet.BLOCKS.size(), styled.size(), "The kinds of block that have a pattern");
    }

    @Test
    @DisplayName("Within one kind of block no word names two concepts, and every concept a block reads has a word")
    void oneWordOneConceptInABlock() {
        Map<Long, List<NotationWord>> wordsOf = new HashMap<>();
        for (NotationWord word : NOTATION_WORDS) {
            wordsOf.computeIfAbsent(word.conceptNid(), ignored -> new ArrayList<>()).add(word);
        }
        long style = nid(BlockNotationSet.Role.STYLE.fqn());
        for (Map.Entry<Long, Set<Long>> block : BLOCK_WORDS.entrySet()) {
            Map<String, Long> named = new HashMap<>();
            for (long concept : block.getValue()) {
                List<NotationWord> words = wordsOf.get(concept);
                assertNotNull(words, fqn(concept) + " is read in " + fqn(block.getKey()) + " and has no word");
                for (NotationWord word : words) {
                    if (word.roleNid() == style) {
                        continue;   // the style heads the block; it is not a word of a line
                    }
                    Long earlier = named.put(word.word(), concept);
                    assertTrue(earlier == null || earlier == concept, "'" + word.word() + "' names both " + fqn(concept)
                            + " and " + (earlier == null ? "" : fqn(earlier)) + " in " + fqn(block.getKey()));
                }
            }
        }
    }

    @Test
    @DisplayName("ANF has a rule for each of its thirty-seven parts: an operand kind, parts that have rules themselves, and at most once or any number")
    void anfFieldRulesAreWellFormed() {
        assertEquals(37, FIELD_RULES.size(), "the parts of an ANF statement that have a rule");
        long roots = 0;
        for (Map.Entry<Long, FieldRule> rule : FIELD_RULES.entrySet()) {
            String where = "the rule of " + fqn(rule.getKey());
            long kind = rule.getValue().kindNid();
            assertTrue(KINDS.contains(kind) || latestIsAParents(kind).contains(operandKindRootNid),
                    where + " names " + fqn(kind) + ", not an operand kind");
            for (long parent : rule.getValue().beneath()) {
                assertNotNull(FIELD_RULES.get(parent), where + " is beneath " + fqn(parent) + ", which has no rule");
            }
            assertTrue(rule.getValue().most() == 0 || rule.getValue().most() == 1, where + " says at most " + rule.getValue().most());
            if (rule.getValue().beneath().isEmpty()) {
                roots++;
            }
        }
        assertEquals(1, roots, "one part is beneath no other: the statement");
        assertTrue(FIELD_RULES.get(nid("ANF statement (IkeFoundation)")).beneath().isEmpty());
    }

    @Test
    @DisplayName("The notation file the module ships is the notation the set declares")
    void committedNotationFileMatchesTheSet() throws Exception {
        String generated = notationFile();
        Path written = Path.of("target", "block-notation", BLOCK_NOTATION_FILE);
        Files.createDirectories(written.getParent());
        Files.writeString(written, generated, StandardCharsets.UTF_8);
        String committedAt = "src/main/resources/network/ike/foundation/ike/terms/" + BLOCK_NOTATION_FILE;
        String committed;
        try (java.io.InputStream in = IkeSource.class.getResourceAsStream(BLOCK_NOTATION_FILE)) {
            assertNotNull(in, "nothing commits the notation file; regenerate by copying " + written + " to " + committedAt);
            committed = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        assertEquals(generated, committed, "the committed notation file has drifted from the set; regenerate by copying "
                + written + " to " + committedAt);
    }

    private static final String BLOCK_NOTATION_FILE = "block-notation.json";

    /**
     * The notation as one file, for programs that open no knowledge base (row BN8): every block
     * style with the pattern whose meaning it names, every word with its concept and its lexical
     * role, and every field with the kind of value it takes and how many times it may appear.
     * Read from the written store, in a fixed order, so the file changes only when the notation does.
     */
    private static String notationFile() {
        long style = nid(BlockNotationSet.Role.STYLE.fqn());
        Map<Long, List<NotationWord>> wordsOf = new HashMap<>();
        Map<String, NotationWord> styles = new TreeMap<>();
        for (NotationWord word : NOTATION_WORDS) {
            if (word.roleNid() == style) {
                styles.put(word.word(), word);
            } else {
                wordsOf.computeIfAbsent(word.conceptNid(), ignored -> new ArrayList<>()).add(word);
            }
        }
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"notation\": ").append(quoted(withoutTag(fqn(notationNid)))).append(",\n");
        json.append("  \"notationId\": ").append(quoted(uuid(notationNid))).append(",\n");
        json.append("  \"styles\": [\n");
        int styleIndex = 0;
        for (NotationWord block : styles.values()) {
            long pattern = PATTERNS_BY_MEANING.get(block.conceptNid()).get(0);
            json.append("    {\n");
            json.append("      \"style\": ").append(quoted(block.word())).append(",\n");
            json.append("      \"meaning\": ").append(quoted(withoutTag(fqn(block.conceptNid())))).append(",\n");
            json.append("      \"meaningId\": ").append(quoted(uuid(block.conceptNid()))).append(",\n");
            json.append("      \"pattern\": ").append(quoted(withoutTag(PrimitiveData.text(pattern)))).append(",\n");
            json.append("      \"patternId\": ").append(quoted(uuid(pattern))).append(",\n");
            json.append("      \"words\": [\n");
            List<NotationWord> words = new ArrayList<>();
            for (long concept : BLOCK_WORDS.get(block.conceptNid())) {
                words.addAll(wordsOf.getOrDefault(concept, List.of()));
            }
            words.sort(Comparator.comparing(NotationWord::word));
            for (int i = 0; i < words.size(); i++) {
                NotationWord word = words.get(i);
                json.append("        {\"word\": ").append(quoted(word.word()))
                        .append(", \"role\": ").append(quoted(withoutTag(fqn(word.roleNid()))))
                        .append(", \"preferred\": ").append(preferredInNotation(word))
                        .append(", \"concept\": ").append(quoted(withoutTag(fqn(word.conceptNid()))))
                        .append(", \"conceptId\": ").append(quoted(uuid(word.conceptNid())));
                FieldRule rule = FIELD_RULES.get(word.conceptNid());
                if (rule != null) {
                    List<String> beneath = new ArrayList<>();
                    rule.beneath().forEach(parent -> beneath.add(quoted(withoutTag(fqn(parent)))));
                    beneath.sort(null);
                    json.append(", \"valueKind\": ").append(quoted(withoutTag(fqn(rule.kindNid()))))
                            .append(", \"beneath\": [").append(String.join(", ", beneath)).append("]")
                            .append(", \"most\": ").append(rule.most());
                }
                json.append(i + 1 < words.size() ? "},\n" : "}\n");
            }
            json.append("      ]\n");
            json.append(++styleIndex < styles.size() ? "    },\n" : "    }\n");
        }
        json.append("  ],\n");
        json.append("  \"parts\": [\n");
        Map<String, Long> parts = new TreeMap<>();
        FIELD_RULES.keySet().forEach(part -> parts.put(withoutTag(fqn(part)), part));
        int partIndex = 0;
        for (Map.Entry<String, Long> part : parts.entrySet()) {
            FieldRule rule = FIELD_RULES.get(part.getValue());
            List<String> beneath = new ArrayList<>();
            rule.beneath().forEach(parent -> beneath.add(quoted(withoutTag(fqn(parent)))));
            beneath.sort(null);
            json.append("    {\"part\": ").append(quoted(part.getKey()))
                    .append(", \"partId\": ").append(quoted(uuid(part.getValue())))
                    .append(", \"valueKind\": ").append(quoted(withoutTag(fqn(rule.kindNid()))))
                    .append(", \"beneath\": [").append(String.join(", ", beneath)).append("]")
                    .append(", \"most\": ").append(rule.most())
                    .append(++partIndex < parts.size() ? "},\n" : "}\n");
        }
        json.append("  ]\n");
        json.append("}\n");
        return json.toString();
    }

    private static boolean preferredInNotation(NotationWord word) {
        PatternFacade dialect = DIALECTS.get(notationNid);
        for (Name name : regularNamesOf(word.conceptNid())) {
            if (name.text().equals(word.word())
                    && acceptabilitiesOf(name.descriptionNid(), dialect).contains(KernelConcept.PREFERRED.nid())) {
                return true;
            }
        }
        return false;
    }

    private static String uuid(long nid) {
        return PrimitiveData.publicId(nid).asUuidArray()[0].toString();
    }

    private static String quoted(String text) {
        return '"' + text.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }
}
