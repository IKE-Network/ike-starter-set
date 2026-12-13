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

import dev.ikm.tinkar.common.id.PublicIds;
import dev.ikm.tinkar.entity.builder.ActiveStamp;
import dev.ikm.tinkar.entity.builder.ConceptBuilder;
import dev.ikm.tinkar.entity.builder.KnowledgeSet;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.EntityProxy;
import dev.ikm.tinkar.terms.KernelConcept;
import dev.ikm.tinkar.terms.PatternFacade;

import java.util.List;

/**
 * Declares a concept set specification as a tree (IKE-Network/ike-issues#1445, the plan of
 * 2026-12-09 under #812 of epic #806, a member of the tree editor family of #1312, over the
 * constructs of #1089; ike-lab-documents topics {@code dev-ditree-editor-skin-family} and
 * {@code dev-expression-language-relations}): the concept set specification pattern, whose one
 * field is a {@code DITREE}, the root of that tree, the keys of the properties a vertex carries,
 * and the parts of SNOMED's Expression Constraint Language, version 2.3, that
 * {@code ExpressionLanguageSet} left without a construct.
 *
 * <p><b>The name.</b> A concept set specification says which concepts are in the set a concept
 * names. KEC ruled on 2026-12-09 that this is its name, as the complex concept has a complex
 * concept specification. An expression constraint is SNOMED's word for a rule an expression has
 * to satisfy, and is kept for the ECL text a specification is read from and written as. A
 * specification is not exactly ECL: it has a path filter, it reads the view, and it leaves parts
 * of ECL out.
 *
 * <p><b>The tree.</b> It has the shape of an EL++ definition. Every vertex under the root yields
 * a concept set, so a focus and its refinements are operands of one Set AND, as an is-a and the
 * roles are operands of one AND in a definition, and ECL's colon is how the text is written, not
 * a vertex. A concept stands as a concept reference, the kernel's leaf, under the operator that
 * says which of its relatives are meant. {@link #VERTEX_MEANINGS} lists what a vertex may mean.
 *
 * <p><b>What KEC ruled on 2026-12-09.</b> Three rulings widen the ruling of 2026-09-17, which
 * bound fifteen ECL constructs and left the rest out. The leaf Any concept is ECL's {@code *}.
 * Every operator of ECL 2.3 has a construct: the four of one level, the top and the bottom of a
 * set, and the reference sets that contain any of a set's concepts. And a specification can test
 * the version a view sees: its status, its module and its time, which ECL writes as concept
 * filters, and its path, which ECL cannot write. The path filter is ours, so it has no ECL
 * binding. With no filter the view decides all four.
 *
 * <p><b>Referenced component.</b> A semantic of the concept set specification pattern references
 * the concept that names the set, one specification for each concept, as SNOMED attaches a query
 * to a reference set concept.
 *
 * <p><b>The concept that names the set.</b> A set made in Komet is named by a concept that is a
 * kind of Concept set, and primitive: what is in the set is said by the specification, and a
 * definition would say it a second time, in a language most specifications cannot be written in.
 * The names of the set are that concept's descriptions.
 */
final class ConceptSetSpecificationSet {

    static final String ROOT_FQN = "Concept set specification model (IkeFoundation)";

    /** The pattern whose one field is the tree of a concept set specification. */
    static final String CONCEPT_SET_SPECIFICATION_PATTERN = fqn("Concept set specification pattern");

    /**
     * The tree's own part that a vertex may mean: the root. The kernel's Concept reference is
     * the second, and has no name in this set.
     */
    static final List<String> OWN_VERTEX_MEANINGS = List.of(
            fqn("Concept set specification root"));

    /**
     * The constructs a vertex may mean, each bound to a spelling in ECL's form. ECL gives every
     * spelling but one: Concept path filter is spelled {@code {{ C pathId }}}, which is ours, in
     * the form ECL gives its three concept filters (IKE-Network/ike-issues#1468, row EX6). Member
     * field constraint and Member field projection are bound too and are not here: the tree
     * does not have them yet.
     */
    static final List<String> BOUND_VERTEX_MEANINGS = List.of(
            fqn("Any concept"),
            fqn("Descendant of"),
            fqn("Descendant or self of"),
            fqn("Child of"),
            fqn("Child or self of"),
            fqn("Ancestor of"),
            fqn("Ancestor or self of"),
            fqn("Parent of"),
            fqn("Parent or self of"),
            fqn("Top of concept set"),
            fqn("Bottom of concept set"),
            fqn("Member of reference set"),
            fqn("Reference set containing any of"),
            fqn("Set AND"),
            fqn("Set OR"),
            fqn("Set difference"),
            fqn("Attribute refinement"),
            fqn("Attribute group refinement"),
            fqn("Attribute count refinement"),
            fqn("Attribute value projection"),
            fqn("Concept set history extension"),
            fqn("Concept status filter"),
            fqn("Concept module filter"),
            fqn("Concept time filter"),
            fqn("Concept path filter"));

    /**
     * Every concept of this set a vertex of the tree may mean: the bound constructs and the
     * tree's own parts. The kernel's Concept reference completes the roster.
     */
    static final List<String> VERTEX_MEANINGS = concatenated(OWN_VERTEX_MEANINGS, BOUND_VERTEX_MEANINGS);

    private static final EntityProxy.Concept IKE_BASE_MODEL_CONCEPT =
            EntityProxy.Concept.make("IKE base model concept", PublicIds.of("bc59d656-83d3-47d8-9507-0e656ea95463"));

    private static final EntityProxy.Concept TAXONOMY_OPERATOR =
            EntityProxy.Concept.make("Taxonomy operator (SOLOR)", PublicIds.of("e9252365-7a43-57ea-bf94-3f23bab4ef99"));

    private ConceptSetSpecificationSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        set.concept(ROOT_FQN).at(inception)
                .synonym("Concept set specification model")
                .definition("The model of a concept set specification as one tree: the root, the keys"
                        + " of the properties a vertex carries, and the values those properties take."
                        + " The operators the other vertices mean are constructs of the expression"
                        + " languages, and are kinds of Taxonomy operator.")
                .isA(IKE_BASE_MODEL_CONCEPT);

        // ── The pattern's meaning and the root ───────────────────────────────────
        concept(set, inception, "Concept set specification", ROOT_FQN,
                "What says which concepts are in the set a concept names, given as an expression"
                        + " and not as a list: descendants of clinical finding whose finding site is a"
                        + " pulmonary valve structure. It is computed under a view, so the same"
                        + " specification selects other concepts when the terminology changes. An"
                        + " expression constraint of SNOMED's Expression Constraint Language is one"
                        + " way to write it. The meaning of the concept set specification pattern.");
        concept(set, inception, "Concept set specification root", ROOT_FQN,
                "The root of the tree. It has one child, the expression whose concept set is the"
                        + " specification's, and none while the specification is being started.");

        // ── The concepts made to name a set ──────────────────────────────────────
        // Ruled on 2026-12-10: a set is named by typing its name, and the concept made for the
        // name is primitive, since a definition would be a second statement of what is in the set.
        // It is beside the model and not under it: the model is the parts of the tree, and this is
        // where the sets a knowledge base has are found.
        set.concept(fqn("Concept set")).at(inception)
                .synonym("Concept set")
                .definition("A concept that names a set of concepts. Which concepts are in the set is said by"
                        + " its concept set specification and never by its definition, so a concept"
                        + " set is primitive: its definition says only that it is a concept set."
                        + " The names of the set are the names of this concept, and a further name"
                        + " is a further description of it. The parent of the concepts made to name"
                        + " a set.")
                .isA(IKE_BASE_MODEL_CONCEPT);

        // ── Vertex properties ────────────────────────────────────────────────────
        concept(set, inception, "Concept set specification property", ROOT_FQN,
                "The key of a property a vertex of a concept set specification carries. A value an"
                        + " attribute is compared with, and the comparison, are carried under the"
                        + " kernel's Literal value and Concrete value operator, as an EL++ feature"
                        + " carries them.");
        property(set, inception, "Least count",
                "The least number of matching attributes an attribute count refinement accepts: a"
                        + " whole number, zero or more.");
        property(set, inception, "Greatest count",
                "The greatest number of matching attributes an attribute count refinement accepts: a"
                        + " whole number. Absent, there is no upper limit, which ECL writes as an"
                        + " asterisk. Zero with a least count of zero asks for concepts without the"
                        + " attribute.");
        property(set, inception, "History profile",
                "Which historical associations a concept set history extension follows: one of the"
                        + " history profile values. Absent, it is the moderate profile, as in ECL.");
        concept(set, inception, "History profile value", ROOT_FQN,
                "The value of a history profile: how far a concept set history extension reaches for"
                        + " retired concepts. A wider profile finds more records and is less sure that"
                        + " each retired concept means what the member means.");
        concept(set, inception, "Minimum history profile", fqn("History profile value"),
                "The narrowest reach: only the associations that say a retired concept means the"
                        + " same as the member. ECL's HISTORY-MIN.");
        concept(set, inception, "Moderate history profile", fqn("History profile value"),
                "The middle reach, and the one ECL takes when no profile is written. ECL's"
                        + " HISTORY-MOD.");
        concept(set, inception, "Maximum history profile", fqn("History profile value"),
                "The widest reach: every kind of historical association. ECL's HISTORY-MAX.");

        // ── The pattern's purpose and field ──────────────────────────────────────
        concept(set, inception, "Concept set specification structure", ROOT_FQN,
                "The purpose of the concept set specification pattern: to carry a concept set"
                        + " specification as one tree, so that its text, its editing and its"
                        + " evaluation read the same structure.");
        concept(set, inception, "Concept set specification tree", ROOT_FQN,
                "The tree that is the specification: the field of the concept set specification"
                        + " pattern.");

        ConceptFacade structure = set.conceptRef(fqn("Concept set specification structure"));
        set.pattern(CONCEPT_SET_SPECIFICATION_PATTERN).at(inception)
                .meaning(set.conceptRef(fqn("Concept set specification")))
                .purpose(structure)
                .field(set.conceptRef(fqn("Concept set specification tree")), structure, KernelConcept.DITREE_FIELD)
                .synonym("Concept set specification pattern")
                .definition("A concept set specification as one tree. The referenced component is the"
                        + " concept that names the set, one specification for each concept, and the"
                        + " one field is the tree, whose root is Concept set specification root. Every"
                        + " vertex under the root yields a concept set.");

        composeConstructs(set, inception);
    }

    /**
     * The parts of ECL 2.3 that had no construct, each typed by what it takes and yields and
     * bound to ECL's spelling, and the path filter, which is ours.
     */
    private static void composeConstructs(KnowledgeSet set, ActiveStamp inception) {
        PatternFacade denotations = set.patternRef(ExpressionLanguageSet.DENOTATION_PATTERN_FQN);
        PatternFacade relations = set.patternRef(ExpressionLanguageSet.RELATION_PATTERN_FQN);
        ConceptFacade anyKind = set.conceptRef("Operand kind (IkeFoundation)");
        ConceptFacade conceptKind = set.conceptRef("Concept kind (IkeFoundation)");
        ConceptFacade conceptSetKind = set.conceptRef("Concept set kind (IkeFoundation)");
        ConceptFacade nullary = set.conceptRef("Nullary (IkeFoundation)");
        ConceptFacade unary = set.conceptRef("Unary (IkeFoundation)");

        // ── The leaf ECL writes as an asterisk ───────────────────────────────────
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Any concept",
                "A taxonomy operator with no operand that yields every concept under the view. As"
                        + " the value of an attribute it asks only that the attribute is there: a"
                        + " finding site, whatever it is. It is not Descendant or self of a root,"
                        + " because the root to stand under differs from one terminology to the next."
                        + " The construct ECL's \"*\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Any concept")),
                        anyKind, conceptSetKind, nullary),
                set, "*", true, "Any concept");

        // ── One level of the hierarchy ───────────────────────────────────────────
        // Ruled in on 2026-12-09. The 2026-09-17 reason for leaving them out stands as a
        // caution in each definition: one level is how the hierarchy was authored.
        String oneLevel = " One level of the hierarchy is how it was authored, and the set changes"
                + " when a concept is put between two others, so no relation to the core is claimed.";
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Child of",
                "A taxonomy operator that yields the concepts directly below a concept under the"
                        + " view, and no deeper ones." + oneLevel + " The construct ECL's \"<!\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Child of")),
                        conceptKind, conceptSetKind, unary),
                set, "<!", true, "Child of");
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Child or self of",
                "A taxonomy operator that yields a concept and the concepts directly below it under"
                        + " the view." + oneLevel + " The construct ECL's \"<<!\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Child or self of")),
                        conceptKind, conceptSetKind, unary),
                set, "<<!", true, "Child or self of");
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Parent of",
                "A taxonomy operator that yields the concepts directly above a concept under the"
                        + " view, and no higher ones." + oneLevel + " The construct ECL's \">!\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Parent of")),
                        conceptKind, conceptSetKind, unary),
                set, ">!", true, "Parent of");
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Parent or self of",
                "A taxonomy operator that yields a concept and the concepts directly above it under"
                        + " the view." + oneLevel + " The construct ECL's \">>!\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Parent or self of")),
                        conceptKind, conceptSetKind, unary),
                set, ">>!", true, "Parent or self of");

        // The field constraint the set already had for one level is the same operator.
        set.concept("Immediate child field constraint (IkeFoundation)").at(inception)
                .semantic(denotations,
                        PublicIds.of(set.uuidFor("Denotation: Immediate child field constraint")),
                        conceptKind, conceptSetKind, unary)
                .semantic(relations,
                        PublicIds.of(set.uuidFor(
                                "Construct relation: Immediate child field constraint is logically"
                                        + " equivalent to Child of")),
                        set.conceptRef(fqn("Child of")), set.conceptRef("Logical equivalence (IkeFoundation)"));

        // ── The top and the bottom of a set ──────────────────────────────────────
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Top of concept set",
                "A taxonomy operator that keeps the members of a concept set that have no ancestor"
                        + " in the set: the most general members. It reads the hierarchy inside the"
                        + " set under the view, which EL++ cannot express, so it is distinct and no"
                        + " relation to the core is claimed. The construct ECL's \"!!>\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Top of concept set")),
                        conceptSetKind, conceptSetKind, unary),
                set, "!!>", true, "Top of concept set");
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Bottom of concept set",
                "A taxonomy operator that keeps the members of a concept set that have no descendant"
                        + " in the set: the most specific members. The bottom of the descendants of a"
                        + " concept is its leaves. It reads the hierarchy inside the set under the"
                        + " view, so it is distinct. The construct ECL's \"!!<\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Bottom of concept set")),
                        conceptSetKind, conceptSetKind, unary),
                set, "!!<", true, "Bottom of concept set");

        // ── From concepts to the reference sets that list them ───────────────────
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Reference set containing any of",
                "A taxonomy operator that takes a concept set and yields the reference sets with an"
                        + " active member that is one of its concepts: Member of reference set read"
                        + " the other way. It reads membership data under the view, not definitions,"
                        + " so it is distinct and no relation to the core is claimed. New in ECL 2.3."
                        + " The construct ECL's \"^R\" names.")
                .semantic(denotations,
                        PublicIds.of(set.uuidFor("Denotation: Reference set containing any of")),
                        conceptSetKind, conceptSetKind, unary),
                set, "^R", true, "Reference set containing any of");

        // ── The version a view sees: status, module, time and path ───────────────
        // ECL writes the first three as concept filters. It has no path and no author. Author
        // is not a filter of the same kind, so there is none; the path filter is ours.
        String byTheView = " It tests the latest version of each member at the view's time and on"
                + " the view's path. With no such filter the view alone decides.";
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Concept status filter",
                "A taxonomy operator that keeps the members of a concept set whose status is one of"
                        + " the given status values: active, inactive, or any." + byTheView
                        + " The given values stand in place of the statuses the view shows, so a"
                        + " specification can ask for inactive concepts under a view that shows active"
                        + " ones. The construct ECL's \"{{ C active }}\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Concept status filter")),
                        conceptSetKind, conceptSetKind, unary),
                set, "{{ C active }}", true, "Concept status filter");
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Concept module filter",
                "A taxonomy operator that keeps the members of a concept set whose module is in a"
                        + " given concept set of modules." + byTheView
                        + " The construct ECL's \"{{ C moduleId }}\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Concept module filter")),
                        conceptSetKind, conceptSetKind, unary),
                set, "{{ C moduleId }}", true, "Concept module filter");
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Concept time filter",
                "A taxonomy operator that keeps the members of a concept set whose version time"
                        + " compares as given with a given time: on or after the first of July."
                        + byTheView + " The construct ECL's \"{{ C effectiveTime }}\" names.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Concept time filter")),
                        conceptSetKind, conceptSetKind, unary),
                set, "{{ C effectiveTime }}", true, "Concept time filter");
        // ECL has no paths. The spelling is ours, in the form of ECL's three concept filters
        // (IKE-Network/ike-issues#1468, row EX6; KEC 2026-12-12).
        ExpressionLanguageSet.eclOperator(operator(set, inception, "Concept path filter",
                "A taxonomy operator that keeps the members of a concept set whose version is on one"
                        + " of a given concept set of paths." + byTheView
                        + " The view sees its own path and every path that one inherits from, so"
                        + " a path filter narrows to some of those. ECL has no paths: the spelling"
                        + " \"{{ C pathId }}\" is ours, in the form ECL gives its concept filters, and"
                        + " a specification written as text with this filter is not standard ECL.")
                .semantic(denotations, PublicIds.of(set.uuidFor("Denotation: Concept path filter")),
                        conceptSetKind, conceptSetKind, unary),
                set, "{{ C pathId }}", true, "Concept path filter");
    }

    static String fqn(String name) {
        return name + " (IkeFoundation)";
    }

    private static List<String> concatenated(List<String> first, List<String> second) {
        List<String> all = new java.util.ArrayList<>(first);
        all.addAll(second);
        return List.copyOf(all);
    }

    private static void concept(KnowledgeSet set, ActiveStamp stamp, String name, String parentFqn,
                                String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(parentFqn));
    }

    private static void property(KnowledgeSet set, ActiveStamp stamp, String name, String definition) {
        concept(set, stamp, name, fqn("Concept set specification property"), definition);
    }

    /** Opens a construct: a named, defined kind of Taxonomy operator, for its typing and binding. */
    private static ConceptBuilder.ActiveScope operator(KnowledgeSet set, ActiveStamp stamp, String name,
                                                       String definition) {
        return set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(TAXONOMY_OPERATOR);
    }
}
