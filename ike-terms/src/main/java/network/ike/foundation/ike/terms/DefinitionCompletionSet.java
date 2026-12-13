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

import dev.ikm.tinkar.entity.builder.ActiveStamp;
import dev.ikm.tinkar.entity.builder.KnowledgeSet;

/**
 * The definition completions of the meaning/purpose audit (IKE-Network/ike-issues#892):
 * every concept any ledger-declared pattern's latest version names as a meaning or
 * purpose — referenced component or field — must carry a textual definition that says
 * something a reader could not already read off the label. The audited inventory (34
 * patterns, 154 distinct meaning/purpose concepts) found 25 base-model chronicle/version
 * field concepts (Public ID field, the five chronicle-kind fields, the five versions
 * field/set pairs, the pattern-version declaration fields, the semantic-version fields,
 * STAMP field, Time field) that never carried a definition description at all. Each is
 * resumed here by its birth FQN (all were opened by the foundation sections'
 * identity-exact ingest) and given its first — and only — definition, grounded in how
 * the chronicle/version meta-model actually uses it.
 * <p>
 * The audit's other defect classes — the label echoes, the terminology-rule revisions
 * (IKE-Network/ike-issues#893), the garbled Semantic data type definition, and the
 * "Sementic" FQN typo — are corrected in place at their section declarations under the
 * inception flatten (IKE-Network/ike-issues#894), so no restatement lives here.
 * <p>
 * Two {@code FoundationFidelityIT} gates hold the audit closed: every Model Feature's
 * meaning differs from its purpose, and every meaning/purpose concept carries a
 * definition whose normalized text differs from its labels — echoes cannot return.
 */
final class DefinitionCompletionSet {

    private DefinitionCompletionSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        // The one declared inception stamp of the pre-release set
        // (IKE-Network/ike-issues#894).
        ActiveStamp completion = Ike.INCEPTION;

        // ── The 25 missing definitions: chronicle-shape fields ──────────
        // Each concept below is resumed by its birth FQN (opened by the foundation
        // sections' identity-exact ingest) and given its first definition description.
        // Meanings say what the field is and holds; the "... set" purposes say why the
        // field is recorded — the same meaning/purpose division of labor the pattern
        // declarations themselves observe (IKE-Network/ike-issues#880).

        set.concept("Public ID field").at(completion)
                .definition("The field kind holding a chronicle's public identity — the"
                        + " universally unique identifiers that name a component across"
                        + " every system it is exchanged with. The first field of every"
                        + " chronicle-shape pattern, recorded to uniquely identify"
                        + " knowledge graph components.");

        set.concept("Component field").at(completion)
                .definition("The field kind whose value references a component of any"
                        + " kind — concept, pattern, semantic, or STAMP. The parent of"
                        + " every reference-valued field kind, and the Component"
                        + " Chronology Pattern's referenced-component meaning: the"
                        + " component whose identity and history the chronicle records.");

        set.concept("Concept field").at(completion)
                .definition("A component field narrowed to concepts: its value references"
                        + " a concept specifically. The parent of the STAMP-dimension"
                        + " field kinds and of a pattern's meaning- and"
                        + " purpose-declaration field kinds, and the Concept Chronology"
                        + " Pattern's referenced-component meaning.");

        set.concept("Pattern field").at(completion)
                .definition("A component field narrowed to patterns: its value references"
                        + " a pattern. The Pattern Chronology Pattern's"
                        + " referenced-component meaning, and the parent of Semantic"
                        + " pattern field.");

        set.concept("Semantic field").at(completion)
                .definition("A component field narrowed to semantics: its value references"
                        + " a semantic. The Semantic Chronology Pattern's"
                        + " referenced-component meaning — the chronicle kind that must"
                        + " also record which pattern its semantic is an instance of and"
                        + " what it is attached to.");

        set.concept("STAMP field").at(completion)
                .definition("A component field whose value references a STAMP — the"
                        + " five-dimension provenance tuple a version was committed with."
                        + " The STAMP Chronology Pattern's referenced-component meaning,"
                        + " and the first field of every version-shape pattern, recorded"
                        + " for version provenance.");

        set.concept("Time field").at(completion)
                .definition("An instant field whose value is the time dimension of a"
                        + " STAMP — when the version was committed.");

        // ── The versions field/set pairs ────────────────────────────────
        // In the chronicle shape the "versions field" is the field's meaning (what the
        // slot is) and the "versions set" its purpose (why it is recorded: the complete
        // history). The version-shape patterns then resume each "versions field" as
        // their own referenced-component meaning.

        set.concept("Component versions field").at(completion)
                .definition("The field kind holding a chronicle's version collection —"
                        + " one entry per committed version of the component. Every"
                        + " chronicle-shape pattern declares it beside the public id, and"
                        + " the Component Version Pattern carries it as its own"
                        + " referenced-component meaning.");

        set.concept("Component versions set").at(completion)
                .definition("Why a chronicle's versions field is recorded: to hold every"
                        + " version the component has ever had — the complete history a"
                        + " chronicle exists to keep alongside its identity.");

        set.concept("Concept versions field").at(completion)
                .definition("The component versions field narrowed to concept chronicles:"
                        + " its value collects a concept's own versions. The Concept"
                        + " Version Pattern's referenced-component meaning.");

        set.concept("Concept versions set").at(completion)
                .definition("Why a concept chronicle's versions field is recorded: to"
                        + " hold every version the concept has ever had — the"
                        + " concept-chronicle specialization of Component versions set.");

        set.concept("Pattern versions field").at(completion)
                .definition("The component versions field narrowed to pattern chronicles:"
                        + " its value collects a pattern's own versions. The Pattern"
                        + " Version Pattern's referenced-component meaning.");

        set.concept("Pattern versions set").at(completion)
                .definition("Why a pattern chronicle's versions field is recorded: to"
                        + " hold every version the pattern has ever had — the"
                        + " pattern-chronicle specialization of Component versions set.");

        set.concept("Semantic versions field").at(completion)
                .definition("The component versions field narrowed to semantic"
                        + " chronicles: its value collects a semantic's own versions. The"
                        + " Semantic version field pattern's referenced-component"
                        + " meaning.");

        set.concept("Semantic versions set").at(completion)
                .definition("Why a semantic chronicle's versions field is recorded: to"
                        + " hold every version the semantic has ever had — the"
                        + " semantic-chronicle specialization of Component versions"
                        + " set.");

        set.concept("STAMP versions field").at(completion)
                .definition("The component versions field narrowed to STAMP chronicles:"
                        + " its value collects a STAMP's own versions. The STAMP version"
                        + " field pattern's referenced-component meaning.");

        set.concept("STAMP versions set").at(completion)
                .definition("Why a STAMP chronicle's versions field is recorded: to hold"
                        + " every version the STAMP has ever had — the STAMP-chronicle"
                        + " specialization of Component versions set.");

        // ── The pattern-version declaration fields ──────────────────────

        set.concept("Pattern meaning field").at(completion)
                .definition("A concept field whose value is a pattern version's declared"
                        + " meaning concept — naming what a semantic of the pattern is"
                        + " about.");

        set.concept("Pattern purpose field").at(completion)
                .definition("A concept field whose value is a pattern version's declared"
                        + " purpose concept — naming why semantics of the pattern are"
                        + " captured.");

        set.concept("Field definition field").at(completion)
                .definition("The field kind naming a pattern version's field-definition"
                        + " slot: each value is one field definition — the meaning,"
                        + " purpose, and data type the pattern declares for one of its"
                        + " fields.");

        set.concept("Field definitions set").at(completion)
                .definition("Why a pattern version's field-definition field is recorded:"
                        + " to hold the pattern's complete, ordered field definitions —"
                        + " the declared shape every semantic of the pattern must fit.");

        // ── The semantic-version and semantic-chronicle fields ──────────

        // Shown as "Semantic's field value", its regular name (IKE-Network/ike-issues#1468, row
        // KC1; KEC 2026-12-12): the term Komet's pattern editor uses for a field's value.
        set.concept("Semantic field field").at(completion)
                .definition("The field kind naming a semantic version's field-value slot:"
                        + " each value is one field the version actually carries, as"
                        + " distinct from the field definition its pattern declares.");

        set.concept("Semantic field fields set").at(completion)
                .definition("Why a semantic version's field-value field is recorded: to"
                        + " hold, together, every field value that version carries — the"
                        + " value-side counterpart to a pattern's Field definitions"
                        + " set.");

        set.concept("Semantic pattern field").at(completion)
                .definition("A pattern field whose value identifies which pattern a"
                        + " semantic is an instance of — the field a semantic chronicle"
                        + " records for pattern membership.");

        set.concept("Semantic referenced component field").at(completion)
                .definition("A component field whose value identifies the component a"
                        + " semantic is attached to — the field a semantic chronicle"
                        + " records for its attachment target.");

        gapRegisterDefinitions(set, completion);
    }

    /**
     * The first definitions of the December 2026 gap register (IKE-Network/ike-issues#1468, rows SS1
     * and SS2): twenty concepts and twenty-nine patterns that had none. Each is resumed by its
     * birth FQN and given its first definition. KEC accepted the drafts on 2026-12-12. Nine terms
     * stay without a definition by his word: Interval Type, Temporal Axiom, El profile set
     * operator and Inverse tree list, whose names do not say enough, and Property set Axioms, Data
     * Property Set Axioms, Feature Role Type, Include Lower Bound and Include Upper Bound, each of
     * which stands beside a term Komet's code uses in its place.
     *
     * <p>The forty-one definitions that only repeated the name (row SS3) are corrected in place at
     * their section declarations, as the audit's other corrections were.
     */
    private static void gapRegisterDefinitions(KnowledgeSet set, ActiveStamp completion) {
        set.concept("Field definition data type field").at(completion)
                .definition("The field kind for the data type that one field definition of a pattern"
                        + " declares: the kind of value the field takes, such as text, a whole number or"
                        + " a component. The parent of the field kinds that are named for a data type.");
        set.concept("Boolean field").at(completion)
                .definition("A field whose declared data type is Boolean: its value is true or false.");
        set.concept("Instant field").at(completion)
                .definition("A field whose declared data type is an instant: its value is one point in"
                        + " time. The parent of Time field.");
        set.concept("Integer field").at(completion)
                .definition("A field whose declared data type is an integer: its value is a whole"
                        + " number.");
        set.concept("String field").at(completion)
                .definition("A field whose declared data type is a string: its value is text. The"
                        + " parent of Public ID field.");
        set.concept("Field definition meaning field").at(completion)
                .definition("A concept field whose value is the meaning that one field definition of a"
                        + " pattern declares: what a value in that field is about.");
        set.concept("Field definition purpose field").at(completion)
                .definition("A concept field whose value is the purpose that one field definition of a"
                        + " pattern declares: why a value in that field is recorded.");
        set.concept("Interval Set Axioms").at(completion)
                .definition("Groups the terms an interval in a definition is written with: its two"
                        + " bounds, whether each bound is open, and its unit of measure.");
        set.concept("Interval role").at(completion)
                .definition("An axiom that restricts a concept by a range of values. It has a role"
                        + " type, a lower and an upper bound, a mark on each bound that says whether the"
                        + " bound is open, and a unit of measure.");
        set.concept("Interval Role Type").at(completion)
                .definition("The key under which an interval role records its role type: the concept"
                        + " that says what the interval is a range of.");
        set.concept("Interval Lower Bound").at(completion)
                .definition("The key under which an interval role records its lower bound, a decimal"
                        + " number.");
        set.concept("Interval Upper Bound").at(completion)
                .definition("The key under which an interval role records its upper bound, a decimal"
                        + " number.");
        set.concept("Lower Bound Open").at(completion)
                .definition("The key under which an interval role records whether its lower bound is"
                        + " open: true when the bound itself is outside the interval, false when it is"
                        + " within.");
        set.concept("Upper Bound Open").at(completion)
                .definition("The key under which an interval role records whether its upper bound is"
                        + " open: true when the bound itself is outside the interval, false when it is"
                        + " within.");
        set.concept("Unit of Measure").at(completion)
                .definition("The key under which an interval role records its unit: the concept for the"
                        + " unit in which both bounds are given.");
        set.concept("Interval property set").at(completion)
                .definition("A set in a definition, directly beneath the definition root, that gathers"
                        + " what the definition says of an interval property, as Property set does for"
                        + " an object property and Data property set for a data property.");
        set.concept("Implication set").at(completion)
                .definition("A set in a definition whose members are implications between properties,"
                        + " such as a chain of two properties that implies a third.");
        set.concept("Default Data Concept").at(completion)
                .definition("The concept a concept field starts with when no other default is given.");
        set.concept("Primordial module").at(completion)
                .definition("The first module: the module of a version that was made before any module"
                        + " was chosen for it. Komet reads a change in this module as newly made.");
        set.concept("Primordial path").at(completion)
                .definition("The first path, which has no origin of its own. The starter set's own"
                        + " versions are on it, so that a view on a path that begins from it reads them"
                        + " at any time.");
        set.pattern("Comment pattern").at(completion)
                .definition("A comment on a component: one field of text, recorded to clarify the"
                        + " component for those who edit it.");
        set.pattern("Component Chronology Pattern").at(completion)
                .definition("Describes any component as fields: its public id, and the set of its"
                        + " versions. It is one of the patterns that describe a component's own form, so"
                        + " that Komet can show and lay out a component's parts as it does a semantic's"
                        + " fields.");
        set.pattern("Component Version Pattern").at(completion)
                .definition("Describes one version of any component as fields: the STAMP it was"
                        + " committed with. One of the patterns that describe a component's own form.");
        set.pattern("Concept field pattern").at(completion)
                .definition("Describes a concept as fields: its public id, and the set of its versions."
                        + " It is the concept's counterpart of the Component Chronology Pattern.");
        set.pattern("Concept Version Pattern").at(completion)
                .definition("Describes one version of a concept as fields: the STAMP it was committed"
                        + " with.");
        set.pattern("Pattern Chronology Pattern").at(completion)
                .definition("Describes a pattern as fields: its public id, and the set of its versions.");
        set.pattern("Pattern Version Pattern").at(completion)
                .definition("Describes one version of a pattern as fields: its STAMP, the meaning and"
                        + " the purpose it declares, and its field definitions.");
        set.pattern("Semantic Chronology Pattern").at(completion)
                .definition("Describes a semantic as fields: its public id, its pattern, the component"
                        + " it refers to, and the set of its versions.");
        set.pattern("Semantic version field pattern").at(completion)
                .definition("Describes one version of a semantic as fields: its STAMP, and the set of"
                        + " its field values.");
        set.pattern("STAMP Chronology Pattern").at(completion)
                .definition("Describes a STAMP as fields: its public id, and the set of its versions.");
        set.pattern("STAMP version field pattern").at(completion)
                .definition("Describes one version of a STAMP as fields: its status, time, author,"
                        + " module and path.");
        set.pattern("EL++ Stated Axioms Pattern").at(completion)
                .definition("A concept's definition as its author stated it: one field, a tree of EL++"
                        + " axioms.");
        set.pattern("EL++ Inferred Axioms Pattern").at(completion)
                .definition("A concept's definition as the reasoner inferred it from what was stated:"
                        + " one field, a tree of EL++ axioms. It is written by the reasoner, never by"
                        + " hand.");
        set.pattern("OWL Axiom Syntax Pattern").at(completion)
                .definition("A component's axioms written out as text in OWL syntax: one field of text.");
        set.pattern("Construct Denotation Pattern (IkeFoundation)").at(completion)
                .definition("What one construct of the expression language takes and what it gives: the"
                        + " kind of its operands, the kind of its result, and how many operands it"
                        + " takes.");
        set.pattern("Literal Denotation Pattern (IkeFoundation)").at(completion)
                .definition("What one literal of the expression language stands for: the kind of its"
                        + " value, and the lower and the upper bound of that value.");
        set.pattern("Construct Relation Pattern (IkeFoundation)").at(completion)
                .definition("A claim that the construct the semantic refers to stands in a relation to"
                        + " a core construct: the core construct, and the relation, which is logical"
                        + " equivalence, definitional extension or conservative extension. The build"
                        + " checks each claim.");
        set.pattern("Expression Language Keyword Pattern (IkeFoundation)").at(completion)
                .definition("One spelling, in one expression language, of a construct, a kind or a"
                        + " literal: the language, the word as it is written, and its lexical role.");
        set.pattern("ELM type position pattern (ELM)").at(completion)
                .definition("One position of one kind of node in ELM's catalogue of nodes: the"
                        + " position, the type of value it takes, the fewest and the most values the"
                        + " schema allows, the schema's note on it, and whether it is kept as a property"
                        + " or as an edge.");
        set.pattern("Data Type Defaults Pattern (IkeFoundation)").at(completion)
                .definition("A default value for each of the sixteen data types a field of a pattern"
                        + " can have, one field for each type. Each default is a value that stands out,"
                        + " so that a field left at its default is seen.");
        set.pattern("Taxonomy Field Constraint Pattern (IkeFoundation)").at(completion)
                .definition("Limits the values of one field of a pattern by the hierarchy: the field"
                        + " that is limited, the kind of limit, and the concept the limit is measured"
                        + " from.");
        set.pattern("Value-set Field Constraint Pattern (IkeFoundation)").at(completion)
                .definition("Limits the values of one field of a pattern to the members of a set: the"
                        + " field that is limited, the pattern whose semantics are the set, the field of"
                        + " that pattern a value is matched to, and how a value must match a member.");
        set.pattern("Starter Set Author Roster Pattern (IkeFoundation)").at(completion)
                .definition("An example of a set that a field's values can be limited to: the authors"
                        + " of the starter set, one semantic for each, with the author and the author's"
                        + " place in the order.");
        set.pattern("Preferred Reviewer Pattern (IkeFoundation)").at(completion)
                .definition("An example pattern: the reviewer preferred for a component, in one field"
                        + " whose values are limited to the starter set's author roster. It shows a"
                        + " Value-set Field Constraint Pattern at work.");
        set.pattern("IKE base model component pattern").at(completion)
                .definition("Marks a component as part of the IKE base model. It has no fields: that"
                        + " the semantic is there is the membership.");
        set.pattern("Komet base model component pattern").at(completion)
                .definition("Marks a component as part of the Komet base model. It has no fields: that"
                        + " the semantic is there is the membership.");
        set.pattern("SOLOR concept assemblage (SOLOR)").at(completion)
                .definition("Marks a concept as one of those a logic coordinate reasons over. It has no"
                        + " fields: that the semantic is there is the membership. Komet's default logic"
                        + " coordinate names this pattern. Solor Concepts Pattern has the same meaning.");
        set.pattern("Solor Concepts Pattern (IkeFoundation)").at(completion)
                .definition("Marks a concept as one of those a logic coordinate reasons over. It has no"
                        + " fields. It has the same meaning as SOLOR concept assemblage, which is the"
                        + " one Komet's default logic coordinate names.");
        set.pattern("Version control path pattern").at(completion)
                .definition("Marks a path concept as a path of version control. It has no fields: that"
                        + " the semantic is there is the membership.");
    }
}
