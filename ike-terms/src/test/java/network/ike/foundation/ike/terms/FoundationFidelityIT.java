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

import dev.ikm.tinkar.terms.KernelConcept;
import dev.ikm.tinkar.terms.KernelPattern;
import dev.ikm.tinkar.common.id.LongIdList;
import dev.ikm.tinkar.common.id.LongIdSet;
import dev.ikm.tinkar.common.id.PublicIds;
import dev.ikm.tinkar.common.service.CachingService;
import dev.ikm.tinkar.common.service.EntityCountSummary;
import dev.ikm.tinkar.common.service.PluggableService;
import dev.ikm.tinkar.common.service.PrimitiveData;
import dev.ikm.tinkar.common.service.ServiceKeys;
import dev.ikm.tinkar.common.service.ServiceProperties;
import dev.ikm.tinkar.common.util.uuid.UuidT5Generator;
import dev.ikm.tinkar.coordinate.Calculators;
import dev.ikm.tinkar.coordinate.language.calculator.LanguageCalculator;
import dev.ikm.tinkar.coordinate.stamp.calculator.Latest;
import dev.ikm.tinkar.coordinate.stamp.calculator.StampCalculator;
import dev.ikm.tinkar.coordinate.stamp.calculator.StampCalculatorWithCache;
import dev.ikm.tinkar.coordinate.stamp.StampCoordinateRecord;
import dev.ikm.tinkar.coordinate.stamp.StampPositionRecord;
import dev.ikm.tinkar.coordinate.stamp.StateSet;
import dev.ikm.tinkar.common.id.LongIds;
import dev.ikm.tinkar.entity.EntityHandle;
import dev.ikm.tinkar.entity.EntityService;
import dev.ikm.tinkar.entity.EntityVersion;
import dev.ikm.tinkar.entity.FieldDefinitionForEntity;
import dev.ikm.tinkar.entity.PatternEntityVersion;
import dev.ikm.tinkar.entity.SemanticEntity;
import dev.ikm.tinkar.entity.SemanticEntityVersion;
import dev.ikm.tinkar.entity.aggregator.TemporalEntityAggregator;
import dev.ikm.tinkar.entity.builder.KnowledgeSet;
import dev.ikm.tinkar.entity.builder.Stamp;
import dev.ikm.tinkar.entity.builder.generator.AxiomDecompiler;
import dev.ikm.tinkar.entity.constraint.MemberMatchEvaluator;
import dev.ikm.tinkar.entity.export.ExportEntitiesToProtobufFile;
import dev.ikm.tinkar.entity.graph.DiGraphEntity;
import dev.ikm.tinkar.entity.graph.DiTreeEntity;
import dev.ikm.tinkar.entity.graph.EntityVertex;
import dev.ikm.tinkar.entity.graph.adaptor.axiom.LogicalAxiomSemantic;
import dev.ikm.tinkar.entity.load.LoadEntitiesFromProtobufFile;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.EntityFacade;
import dev.ikm.tinkar.terms.EntityProxy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The round-trip fidelity gate for the full starter-set ingest (IKE-Network/ike-issues#872):
 * replay the ingested ledger into a fresh store, export, and compare entity-for-entity
 * against the original unreasoned starter artifact — {@code GeneratorEndToEndIT}'s own
 * content-equivalence check (FQN text, isA parents), generalized from 3 hand-picked
 * samples to every one of the ~407 pre-existing components, run against the real,
 * committed {@link IkeSource} rather than a temp-dir/in-process-compiled stand-in.
 * <p>
 * One store lifecycle for the whole class (a second {@code PrimitiveData} lifecycle
 * cannot start once the first stops within a JVM): the baseline is loaded and
 * snapshotted once in {@link #loadAndSnapshot()}, then every {@code @Test} method
 * inspects that same already-replayed store.
 */
class FoundationFidelityIT {

    private static StampCalculator calculator;
    private static LanguageCalculator languageCalculator;
    private static final Map<Long, String> FQN_BEFORE = new HashMap<>();
    private static final Map<Long, Set<Long>> IS_A_PARENTS_BEFORE = new HashMap<>();
    private static final Map<Long, Integer> VERSION_COUNT_BEFORE = new HashMap<>();
    private static long conceptsBefore;
    private static long patternsBefore;

    /** New concepts the identity-exact ingest itself mints: the module, the root, IKE Community. */
    private static final long INGEST_BOOTSTRAP_CONCEPTS = 3;
    /**
     * New concepts {@code ConstraintPatternSet} (30 — see below),
     * {@code PatternShapeRefinementSet} (2 for Comment pattern + 22 for the
     * remaining 15 revised patterns and the STAMP model's Time + 7 for the
     * IKE-Network/ike-issues#891 Model-Feature pointer fixes = 31 — the #891 fixes mint Originated Module,
     * Origin Module Set, Originated Path, Branch Source, Branch Point, Identified
     * Component, Axiomatized Component, and Axiom Expression (+8) while Origin
     * Subject — whose definition misdescribed the origin-path field as naming the
     * record's subject — is never created (−1)), {@code AssemblageTerminologySet} (1 — Set
     * membership), and {@code LegacyTerminologySet} (1 — Legacy) deliberately author, all
     * IKE-Network/ike-issues#880 (meaning/purpose rigor across the pattern-shape audit,
     * retiring "assemblage" from this set's own terminology, then flagging dormant/
     * superseded content as Legacy); plus {@code DefaultsAndTemplatesSet} (3 — Default
     * value concept, Template concept, Defaults and templates module,
     * IKE-Network/ike-issues#885); plus {@code DataTypeDefaultsSet} (19 — sixteen field
     * meaning concepts, one shared field purpose, and the Data Type Defaults Pattern's
     * own meaning and purpose, IKE-Network/ike-issues#885).
     * <p>
     * {@code ConstraintPatternSet}'s 30 was 29 before the IKE-Network/ike-issues#890
     * one-pattern-per-parameter-shape refactor: under the pre-bronze never-created
     * doctrine, the "Field constraint kind" umbrella is replaced by "Taxonomy field
     * constraint kind" (count-neutral rename-as-new-identity), the "Value-set field
     * constraint" kind concept and the "Concept field constraint" mechanism concept are
     * never created (−2 — value-set membership is now a pattern shape, not a kind, and
     * the mechanism concept's narrative moved to Constrained Pattern), and the member
     * match relation seam mints "Member match relation", "Equal match relation", and the
     * "Match Rule" field purpose (+3).
     * <p>
     * The IKE-Network/ike-issues#950 taxonomy repair adds 9: {@code GraphModelSet} mints
     * Graph, Tree, Directed tree, and EL++ ditree (+4); {@code CoordinateModelSet} mints
     * View coordinate model and the Stamp/Edit/Navigation coordinate properties families
     * (+4); and {@code DefaultsAndTemplatesSet} mints the Defaults and templates model
     * root the formerly-flat defaults/templates/constraints terminology re-homes under
     * (+1).
     * <p>
     * The IKE-Network/ike-issues#952 two-parent root and dual licensing add 3:
     * {@code StampModelSet} mints STAMP (+1) and {@code LicenseModelSet} mints License
     * and Apache 2.0 license (+2).
     * <p>
     * The IKE-Network/ike-issues#937 closure follow-through adds 3:
     * {@code ProseElementSet} declares the shared prose-element role concepts at their
     * foundation home — Prose element, Prose content, and Element content, adopted
     * RichSurfaceTerms identities the prose pattern's declaration references.
     * <p>
     * The IKE-Network/ike-issues#1089 query-operator apparatus adds 164:
     * {@code ExpressionLanguageSet} mints the Expression language model root (+1), the
     * Expression language family with CQL, ECL, and EL++ (+4), and their three dialects
     * (+3); the closed taxonomies Lexical role (+7), Construct relation (+4), Operand kind
     * (+12), and Arity (+4); six field-meaning concepts (+6); eighteen pattern
     * meaning/purpose concepts (+18); Generic AND (+1; Generic OR is
     * the inherited Or concept, renamed); the Logical expression vertex home (+1); the
     * Indeterminate result and the three presence literals (+4); Presence AND, OR, and NOT (+3); the five measure
     * relations (+5); the Statement measure family with its eleven members, four on the performance side, two on the request side, and Repetition measure with five (+13); the seven
     * concept-set operators (+7); the three set operations (+3); and the Statement operator family with its seven
     * members (+8); and the Criterion family with Topic constraint, Circumstance
     * constraint, Measure comparison, and Association constraint (+5); and the Measure
     * operator family with Measure addition, subtraction, multiplication, and division
     * and the lower bound, upper bound, width, and whole unit operators (+9), with Measure aggregate
     * and its six members beneath it (+7); and the time vocabulary: Unit of time with its
     * eight units, Time scale with three scales, Gregorian calendar, and Time reading with
     * Instant and Period, and Time zone with UTC offset (+19); and the days-covered pass:
     * Measure outer span and Measure inner span under Measure operator, and Measure list
     * operator with Measure list merge and Measure list split (+5); and ECL's remainder:
     * Attribute group refinement, Attribute count refinement, Attribute value projection,
     * and Concept set history extension (+4); and the conditionals pass: Conditional,
     * Presence implication, and Presence exclusive OR (+3); and Correlation constraint, the
     * fifth criterion (+1); Measure conversion (+1); and the presence aggregates Measure all
     * present and Measure any present with their closed-world readings (+4); and the reference-set
     * member fields, Member field constraint and Member field projection (+2); and the model information
     * section (IKE-Network/ike-issues#1115): the Data model parent, its three purposes, five dialects, and
     * sixty-five field meanings, and the unresolved marker (+75); and the node-kind section (#1116): the
     * Nullary arity, the List and Tuple kinds, ten constructs the first families lacked, Circumstance kind
     * with its three kinds, Statement reading with its nine readings, the Model bridge purpose, and four
     * field meanings (+32). Every other construct it types or binds (EL++ AND, Is-a, Existential
     * restriction, the five comparison operators, the two taxonomy field constraint kinds)
     * is a resumed declared identity, not a mint.
     */
    /**
     * The IKE-Network/ike-issues#468 AsciiDoc document model adds 70: {@code AsciiDocModelSet}
     * mints the AsciiDoc document module and model root, the element kinds (document, section,
     * block and seventeen block kinds, the inline reference family of six, the composition
     * pair), the twenty-five fields and purposes, and the git-provenance family (model root,
     * author/module/path homes, purpose, git source and its two fields, affirmation and its
     * two fields).
     * <p>
     * The IKE-Network/ike-issues#844 shared block model adds 11 net: {@code DocumentStructureSet}
     * mints 29 (the model root, Structured document, Document element, section, block and nine
     * block kinds, the document field family of five with its parent and purpose, and the journal
     * four: Conversation journal, Conversation turn, Komet assistant, Conversation journal module)
     * while 18 leave {@code AsciiDocModelSet} (the twelve element kinds and six fields and purposes
     * it now shares); {@code ProseElementSet} adopts 3 RichSurfaceTerms identities for the journal
     * manifest (Journal manifest, Journal elements, Element order).
     * <p>
     * {@code AnnotationModelSet} (IKE-Network/ike-issues#1300) adds 10 — Annotation model,
     * Annotation, Annotation kind, Uncategorized comment, Judgment, Refutation, Reviewed
     * provenance, Reviewed version, Annotated elements, Review module — and takes over
     * Affirmation from {@code AsciiDocModelSet}, whose Affirmed lines and Affirms trailer
     * retire with the affirmation pattern: net 8.
     * <p>
     * {@code ActionModelSet} (ike-lab-documents topic {@code dev-komet-actions}) adds 23: Action
     * model; the definition family (Action definition, Action performance, Input pattern, Result
     * pattern, Model instructions); Action record, Action input and Performed action; Action result, Action outcome and its three
     * outcomes, Written version, Outcome message; Komet action and its four children by what an
     * action does; and Activate component and Inactivate component. Editing a document block
     * (IKE-Network/ike-issues#1306) adds 2: Edit document block and Replacement text; editing a sentence
     * (IKE-Network/ike-issues#1313) adds 1, Edit document sentence. Adding and
     * editing an ANF statement (IKE-Network/ike-issues#1312) adds 2: Add ANF statement and Edit ANF
     * statement, whose input field reuses the ANF statement set's ANF statement tree.
     * Promoting a topic to a complex concept (IKE-Network/ike-issues#1312) adds 2: Promote to
     * complex concept and Complex concept name. Adding and deleting a document block
     * (IKE-Network/ike-issues#806, #1300) adds 3: Add document block, Delete document block and
     * Block kind, the insertion input's field; and {@code AnnotationModelSet} adds Retraction, 1.
     * Annotations of sentence fragments (the segments design's decision 9, revised 2026-10-31)
     * add 2 to {@code AnnotationModelSet}: Not clinical, a kind, and Text range, the Annotation
     * pattern's fifth field.
     * <p>
     * {@code SourceReleaseModelSet} (IKE-Network/ike-issues#1304) adds 15: Knowledge base
     * provenance model and its purpose; Source release and its seven fields (Release name,
     * Release date, Release artifact, Origin checksum, Importer, Modules written, Base releases);
     * Knowledge base composition and its four fields (Assembly inputs, Source releases, Assembly
     * classifier, Assembled).
     * <p>
     * {@code ChangeTrackingModelSet} (IKE-Network/ike-issues#1308) adds 12: Change tracking and
     * Change tracking module; Change transaction; Transaction name, Transaction state and its three
     * states (open, committed, cancelled); Change basis, Change basis path, External change basis;
     * and Transaction components.
     * <p>
     * The registry ({@code SourceReleaseModelSet}, IKE-Network/ike-issues#1304) adds 18: the IKE
     * Registrar, the IKE Registry module and the IKE Registry path; Release registration and its new
     * fields (Resolved version, Importer options, Stamps written, Components written, Components
     * versioned, Components unchanged, Semantics retired); Assembly registration and Release
     * registrations; Export registration and its four fields (Export file, Export selection, Output
     * checksum, Components exported).
     * <p>
     * {@code AnfStatementSet} (IKE-Network/ike-issues#1312) adds 64, Subject of record not applicable
     * since 2026-11-06 (IKE-Network/ike-issues#1339): ANF statement model; ANF
     * statement and ANF statement element; the context and its six envelope attributes, with the
     * subject of record a statement about a group names; timing and
     * purpose; the twelve performance attributes; the ten request attributes with the repetition
     * clause and its five measures; the narrative text; the associated statement; ANF statement
     * property and its thirteen keys; Statement association and its ten types; and the pattern's
     * purpose and field, ANF statement structure and ANF statement tree. The circumstance kinds it
     * reuses are {@code ElmNodeKindSet}'s and count there.
     * <p>
     * {@code ComplexConceptSet} (IKE-Network/ike-issues#1312) adds 27: Complex concept model;
     * Complex concept specification and Complex concept element with its five vertex meanings;
     * Complex concept property and its seven keys; Expansion conjunction type and its two values;
     * Unsafe distribution handling and its three values; Expansion association and Precondition
     * association; and the pattern's purpose and field, Complex concept structure and Complex
     * concept tree.
     * The Complex concepts module, where promoted topics are written, adds 1.
     * <p>
     * {@code DecisionTreeSet} (dev-decision-tree-blocks, under IKE-Network/ike-issues#806) adds 46, the Count cost measure since 2026-11-01 and
     * Share of the subject group since 2026-11-06 (IKE-Network/ike-issues#1339):
     * Decision tree model; Decision tree; Decision tree node and its five kinds; Decision measure
     * and its four kinds; Decision tree property and its eight keys; Decision measure semantic and
     * its four semantics; Valuation coordinate properties and its five dimensions; Basis kind and
     * its three kinds; Derivation kind and its five kinds; and the pattern's purpose and field,
     * Decision tree structure and Decision tree content.
     * <p>
     * {@code CalculatorSet} (dev-calculator-blocks, under IKE-Network/ike-issues#806) adds 30:
     * Calculator model; Calculator; Calculator element and its twelve kinds; Calculator property
     * and its six keys; When-missing policy and its three policies; the Natural logarithm and Cox
     * survival derivation kinds under Derivation kind; and the pattern's purpose and field,
     * Calculator structure and Calculator content.
     * <p>
     * {@code GuidedWorkflowModelSet} (dev-guided-workflow, IKE-Network/ike-issues#1390) adds 32:
     * Guided workflow model; Guided workflow; Workflow step and its three kinds by who performs
     * them (Tool step, Language model step, Person step); Workflow definition, Step definition and
     * their purpose, Workflow guidance; the four fields Workflow steps, Workflow state rules, Needed
     * steps and Step rules; the intake of a 510(k) submission from its eSTAR export with its nine
     * steps; and its two rule sets with their seven rules. {@code RuleModelSet}
     * (dev-rules-as-knowledge, IKE-Network/ike-issues#1391) adds 8: Rule model, Komet rule and
     * Komet rule set; and, for the Rule source pattern, its meaning Rule source, its purpose Rule
     * execution, and its three fields Rule set text, Declared rules and Rules API version.
     * <p>
     * Komet links (dev-komet-links, IKE-Network/ike-issues#1397) add 3 to {@code ActionModelSet}:
     * Open component and Open document, the first navigate actions, and Copy link, the first read action.
     * <p>
     * Removing, sharing, exporting and importing data (IKE-Network/ike-issues#1313) add 10 to
     * {@code ActionModelSet}: Storage action; Remove from knowledge base, Share document, Make
     * document local, Delete document, Export to file and Import from file; and the fields Acted on
     * together, File location and Replace existing data.
     * <p>
     * {@code AuthorResponsibilitySet} (IKE-Network/ike-issues#1399) adds 6: for the Responsible person
     * pattern, its meaning Author responsibility, its purpose Author attribution, its two fields
     * Responsible person and Responsibility reason, and the two reasons Directed assistant and Earlier
     * identity.
     * <p>
     * {@code ConceptSetSpecificationSet} (IKE-Network/ike-issues#1445, a member of the family of
     * #1312) adds 25: Concept set specification model; Concept set specification and Concept set
     * specification root; Concept set specification property and its three keys; History profile
     * value and its three values; the pattern's purpose and field, Concept set specification
     * structure and Concept set specification tree; and twelve constructs for the parts of ECL 2.3
     * that had none: Any concept, the four operators of one level, the top and the bottom of a
     * concept set, Reference set containing any of, and the four concept filters, of which the path
     * filter is ours. Writing a specification (#1445) adds 2: Add concept set specification and
     * Edit concept set specification.
     * Naming a set (#1445, ruled 2026-12-10) adds 4: Concept set, the parent of the concepts made to
     * name a set; Concept set name; and the actions Add concept set and Add concept set name.
     * The starter set gap batch (IKE-Network/ike-issues#1468) adds 209, by the set that declares
     * them: {@code RulesEngineActionSet} 40 and {@code RuleModelSet} 17 (the actions Komet's rules
     * offer, their inputs, and the rules and rule sets that had no concept); {@code ActionModelSet}
     * 12 and {@code ZulipSet} 7 (actions for a document, a search and a post, with their inputs);
     * {@code AsciiDocModelSet} 3 (the Git repository of a document); {@code DecisionMethodSet} 40
     * (the decision method and the decision record); {@code BenefitRiskSet} 31 and
     * {@code DeviceRecordSet} 20 (the value tree, the effects table, the device record and the
     * filed finding as models of their own); {@code DecisionTreeSet} 6 (the graphlet model, US
     * dollar, quality-adjusted life year and the counted basis); {@code BlockNotationSet} 17 (the
     * notation of a document's blocks: its roles, kinds and the terms of its two patterns);
     * {@code ComplexConceptClauseSet} 11 (the clause editor's model); and
     * {@code ExpressionLanguageSet} 5 (the Presence scale, Statement retrieval, and the integer,
     * quantity and code literals). The batch also stops restating one concept, Field value field
     * ({@link #DELIBERATELY_NOT_RESTATED}), which is no addition.
     */
    private static final long AUTHORED_CONTENT_CONCEPTS = 456 + 70 + 11 + 8 + 23 + 15 + 2 + 12 + 1 + 18 + 64 + 5 + 21 + 2 + 27 + 2 + 1 + 19 + 1 + 46 + 4 + 30 + 2 + 32 + 8 + 10 + 6 + 25 + 2 + 4 + 1 + 1 + 1 + 209;   // + Open component, Copy link and Open document (#1397); + the storage actions (#1313); + Not clinical and Text range (decision 9 revised); + Add document block, Delete document block, Block kind and Retraction (#806, #1300); + Nothing, the bottom concept (ClassificationModelSet); + the ANF statement set (64: 63 and Subject of record not applicable of 2026-11-06, #1312, #1339); + DataKindSet (5: the four of InstanceDataSet and Shared module of 2026-11-22) and DocumentVertexSet (21) (#1313); + Add ANF statement and Edit ANF statement (#1312); + ComplexConceptSet (#1312); + Promote to complex concept, Complex concept name, Complex concepts module (#1312); + DocumentSegmentSet (19) and Edit document sentence (1) (#1313); + DecisionTreeSet (46: 44, the Count cost measure of 2026-11-01 and Share of the subject group of 2026-11-06, #1339) (dev-decision-tree-blocks) + CalculatorSet (30) (dev-calculator-blocks); + GuidedWorkflowModelSet (32, #1390) and RuleModelSet (8: the three parents and the Rule source pattern's meaning, purpose and three fields, #1391); + AuthorResponsibilitySet (6, #1399); + ConceptSetSpecificationSet (25, #1445); + Add concept set specification and Edit concept set specification (#1445)
    /**
     * New patterns {@code ConstraintPatternSet} (4, IKE-Network/ike-issues#880 as
     * refactored by IKE-Network/ike-issues#890 — the never-created Concept Field
     * Constraint Pattern's union-by-sentinel shape is split into the Taxonomy Field
     * Constraint Pattern and the Value-set Field Constraint Pattern, one per parameter
     * shape, alongside the Starter Set Author Roster and Preferred Reviewer worked
     * examples), {@code AssemblageTerminologySet} (1 — Solor Concepts Pattern, the
     * IKE-native replacement for the dormant SOLORConceptAssemblage), and
     * {@code DataTypeDefaultsSet} (1 — Data Type Defaults Pattern,
     * IKE-Network/ike-issues#885) deliberately author; plus {@code ProseElementSet}
     * (1 — the shared Prose element pattern, an adopted RichSurfaceTerms identity
     * declared at its foundation home so the set's own prose semantics satisfy
     * referential closure, IKE-Network/ike-issues#937).
     * <p>
     * The IKE-Network/ike-issues#1089 apparatus adds 7 — the Expression Language
     * Keyword Pattern, the Construct Denotation Pattern, the Literal Denotation
     * Pattern, the Construct Relation Pattern, and the CQL, ECL, and EL++ Dialect
     * Patterns ({@code ExpressionLanguageSet}). {@code ElmTreeSet} adds 3 (IKE-Network/ike-issues#1110:
     * the tree, ordered list, and reference patterns), {@code UcumModelSet} 4 (#1114: the unit, prefix,
     * and composed unit patterns and the UCUM dialect), and {@code ModelInformationSet} 13 (#1115: the
     * model, requirement, class, element, context, relationship, and conversion records, the class
     * mark, and the FHIR, QDM, QUICK, QI-Core, and US Core dialect patterns); and {@code ElmNodeKindSet} 2
     * (#1116: the Model Class Bridge Pattern and the Model Element Reading Pattern).
     * The starter set gap batch (IKE-Network/ike-issues#1468) adds 25: {@code DecisionMethodSet} 7,
     * {@code ActionModelSet} 4, {@code RulesEngineActionSet} 4, {@code BlockNotationSet} 3 (the
     * notation's dialect, the words a block reads and the rule of a field), {@code BenefitRiskSet}
     * 2 and {@code DeviceRecordSet} 2 (a pattern for each block that was kept as a decision tree),
     * and one each in {@code AsciiDocModelSet} (the Git repository pattern), {@code DecisionTreeSet}
     * (the graphlet model pattern) and {@code ComplexConceptClauseSet} (the clause pattern).
     */
    private static final long AUTHORED_CONTENT_PATTERNS = 36 + 12 + 1 + 3 + 2 + 1 + 1 + 1 + 3 + 1 + 1 + 1 + 1 + 1 + 1 + 1 + 1 + 2 + 1 + 3 + 1 + 1 + 1 + 2 + 25;   // + the Data group, File export and File import input patterns (#1313); + the Document block insertion input pattern (#806, #1300); + the Complex concept promotion input pattern (#1312); + the Complex concept pattern (ComplexConceptSet, #1312); + the ANF statement tree input pattern (#1312); + the Document vertex pattern, a template (DocumentVertexSet, #1313); + the ANF statement pattern (AnfStatementSet, #1312); + the Release, Assembly and Export registration patterns (#1304); + the Change transaction pattern (ChangeTrackingModelSet, #1308); + the Inferred equivalence pattern (ClassificationModelSet); + the Document block edit input pattern (#1306); + the Source release and Knowledge base composition patterns (SourceReleaseModelSet, #1304); + the Action definition, Component action input and Version change result patterns (dev-komet-actions); + the AsciiDoc document attributes, block and eight reference patterns, git source and affirmation (#468); + the adopted journal manifest pattern, the block pattern having moved to DocumentStructureSet (#844); the affirmation pattern became the Annotation pattern (#1300); + the Decision tree pattern (DecisionTreeSet, dev-decision-tree-blocks); + the Calculator pattern (CalculatorSet, dev-calculator-blocks); + the Workflow definition pattern and the Step definition pattern (GuidedWorkflowModelSet, #1390); + the Rule source pattern (RuleModelSet, #1391); + the Responsible person pattern (AuthorResponsibilitySet, #1399); + the Concept set specification pattern (ConceptSetSpecificationSet, #1445); + the Concept set specification tree input pattern (#1445)
    /**
     * Concepts a catalog import mints, never authored by hand: {@code ElmNodeCatalogSet},
     * generated from HL7's ELM schemas at cqframework/clinical_quality_language v5.3.0 by
     * {@code ike:schema-import} (IKE-Network/ike-issues#1104): 270 types, 143 position
     * names, 9 schema primitives, 1 type of another schema referred to, 3 enumerations with
     * 14 values, and the family's own 11 concepts (the root, three parents, the pattern's
     * meaning and purpose, and five field meanings). Regenerated, never edited; the count
     * moves only when the pinned release does.
     */
    private static final long IMPORTED_CATALOG_CONCEPTS = 463;
    /**
     * Concepts the set adopts under their established identities, as the set became the
     * source of the platform's terms: constants live code uses that
     * the Tinkar starter data never held. {@code SCTID}, the identifier source of the SNOMED CT
     * identifiers the SNOMED knowledge base carries.
     */
    private static final long ADOPTED_ESTABLISHED_CONCEPTS = 1;
    /** Patterns a catalog import mints: the ELM type position pattern. */
    private static final long IMPORTED_CATALOG_PATTERNS = 1;

    /**
     * Components whose stated-axiom semantic's own historical versions resolve to more
     * than one distinct (simpleIsA, parents) shape — detected directly from the raw
     * version history (bypassing calculator "latest" resolution), before replay.
     * Excluded from {@link #isAParentsUnchanged()}: for exactly these components,
     * the calculator's "latest" resolution was observed to answer differently before
     * vs. after replay, even though replay adds no new version to their axiom semantic
     * (confirmed empirically — same version count before and after). In the baseline
     * they are the 64 stated definitions with more than one version: four or five
     * versions each, all on the Primordial path, from one authoring session on
     * 27 June 2025. The baseline has no stated definition on the Development path.
     * The cause was not found: this is a calculator characteristic, not a defect in
     * the #869 generator — nothing was silently generated wrong (no manifest note was
     * dropped for these components; their axiom semantics gained no new version).
     * Logged, not silently dropped; tracked as IKE-Network/ike-issues#875 for deeper
     * investigation rather than fixed here.
     */
    private static final Set<Long> HISTORICALLY_AMBIGUOUS_AXIOM_NIDS = new HashSet<>();

    /**
     * The stamp nids present in the baseline store before replay — every stamp any
     * concept, pattern, or semantic version references. Snapshotted in
     * {@link #loadAndSnapshot()}; {@link #replayIntroducesExactlyTheInceptionStamps()}
     * asserts the replay adds exactly the two inception stamps and the retirement stamp
     * beyond these (IKE-Network/ike-issues#894, #1124).
     */
    private static final Set<Long> BASELINE_STAMP_NIDS = new HashSet<>();

    /**
     * UUIDs of pre-existing concepts whose declared fully qualified name deliberately
     * diverges from the baseline artifact — each written in place at its section
     * declaration under the inception flatten (IKE-Network/ike-issues#894) — mapped to
     * the expected FQN text. {@link #fqnTextUnchanged()} asserts against this text for
     * exactly these nids, instead of the pre-replay snapshot every other component is
     * held to. This registry is the durable record of the baseline divergence.
     */
    private static final Map<UUID, String> DELIBERATELY_RENAMED_FQNS = Map.ofEntries(
            // foundation.Section3/13/18: retiring "assemblage" from this set's own
            // terminology (IKE-Network/ike-issues#880).
            Map.entry(UUID.fromString("16486419-5d1c-574f-bde6-21910ad66f44"), "Concept pattern for logic coordinate"),
            Map.entry(UUID.fromString("cfd2a47e-8169-5e71-9122-d5b73efd990a"), "Stated pattern for logic coordinate"),
            Map.entry(UUID.fromString("9ecf4d76-4346-5e5d-8316-bdff48a5c154"), "Inferred pattern for logic coordinate"),
            Map.entry(UUID.fromString("c060ffbf-e95f-5960-b296-8a3255c820ac"),
                    "Dialect pattern preference list for language coordinate"),
            // foundation.Section19: dropping misleading "display field" wording from the
            // five ConceptToDataType-confirmed concepts (#880 follow-up).
            Map.entry(UUID.fromString("a46aaf11-b37a-32d6-abdc-707f084ec8f5"), "String data type"),
            Map.entry(UUID.fromString("fb00d132-fcc3-5cbf-881d-4bcc4b4c91b3"), "Component data type"),
            Map.entry(UUID.fromString("ac8f1f54-c7c6-5fc7-b1a8-ebb04b918557"), "Concept data type"),
            Map.entry(UUID.fromString("32f64fc6-5371-11eb-ae93-0242ac130002"), "DiTree data type"),
            Map.entry(UUID.fromString("6efe7087-3e3c-5b45-8109-90d7652b1506"), "Float data type"),
            // foundation.Section19: the seven more "display field" FQNs the Data Type
            // Defaults Pattern's field declarations anchor by UUID (IKE-Network/ike-issues#885).
            Map.entry(UUID.fromString("d6b9e2cc-31c6-5e80-91b7-7537690aae32"), "Boolean data type"),
            Map.entry(UUID.fromString("ff59c300-9c4e-5e77-a35d-6a133eb3440f"), "Integer data type"),
            Map.entry(UUID.fromString("b413fe94-4ada-4aee-96f9-22be19699d40"), "Decimal data type"),
            Map.entry(UUID.fromString("dbdd8df2-aec3-596b-88fc-7b83b5594a45"), "Byte array data type"),
            Map.entry(UUID.fromString("b168ad04-f814-5036-b886-fd4913de88c8"), "Array data type"),
            Map.entry(UUID.fromString("60113dfe-2bad-11eb-adc1-0242ac120002"), "DiGraph data type"),
            Map.entry(UUID.fromString("9c3dfc88-51e4-5e51-a59a-88dd580162b7"), "Semantic data type"),
            // The Component Id pair (KEC-decided): "display list"/"display set" FQNs evaded
            // the textual "display field" rule on grammar, not merit (IKE-Network/ike-issues#885).
            Map.entry(UUID.fromString("e553d3f1-63e1-4292-a3a9-af646fe44292"), "Component Id list data type"),
            Map.entry(UUID.fromString("e283af51-2e8f-44fa-9bf1-89a99a7c7631"), "Component Id set data type"),
            // foundation.Section71: the "Sementic version field pattern" FQN typo fix
            // (IKE-Network/ike-issues#892). A pattern, not a concept — fqnTextUnchanged's
            // snapshot covers concepts only, so this entry records the deliberate rename
            // for the registry's own completeness (and gates it, should pattern FQNs ever
            // join the snapshot).
            Map.entry(UUID.fromString("82f93e84-cee1-44bc-bb6d-4cc2a722048b"), "Semantic version field pattern"),
            // foundation.Section66: the fused "NavigationCoordinate/Directed graph" entry
            // split (IKE-Network/ike-issues#950) — the structure meaning keeps this birth
            // identity under the plain name; the coordinate meaning is a fresh concept
            // (Navigation coordinate properties, CoordinateModelSet).
            Map.entry(UUID.fromString("47a787a7-bdce-528d-bfcc-fde1add8d599"), "Directed graph"),
            // foundation.Section6 once corrected the baseline's unbalanced-paren birth FQN
            // "KOMET user list (SOLOR" in place (IKE-Network/ike-issues#950); the concept is
            // no longer in the set's source (DELIBERATELY_NOT_RESTATED) — no entry.
            // foundation.Section41: the query-operator naming discipline (IKE-Network/ike-issues#1089)
            // — the inherited And is the EL++ instance of Generic AND, the inherited Or is the
            // Generic OR itself, each renamed in place and keeping its identity.
            Map.entry(UUID.fromString("fa113d51-07d2-587c-8930-0bce207d506d"), "EL++ AND (SOLOR)"),
            Map.entry(UUID.fromString("2c940bcf-22a8-5fc9-b232-580021e758ed"), "Generic OR (SOLOR)"),
            // The vocabulary is IKE's; Tinkar names legacy artifacts only (IKE-Network/ike-issues#1124):
            // foundation.Section7, the base model's own root; foundation.Section6, the user the
            // baseline's versions name as author; foundation.Section71, the base-model membership
            // pattern (a pattern, recorded for the registry's completeness as above).
            Map.entry(UUID.fromString("bc59d656-83d3-47d8-9507-0e656ea95463"), "IKE base model concept"),
            Map.entry(UUID.fromString("dd96b2ea-6d7b-3791-ad74-bbdc67c493c1"), "Baseline starter data author (User)"),
            Map.entry(UUID.fromString("6070f6f5-893d-5144-adce-7d305c391cf9"), "IKE base model component pattern")
    );
    private static final Map<Long, String> DELIBERATELY_RENAMED_FQNS_BY_NID = new HashMap<>();

    /**
     * UUIDs of pre-existing concepts whose stated definition deliberately names no parent
     * at all (IKE-Network/ike-issues#1124): the base root, Integrated Knowledge Management,
     * which the baseline stated as its own parent — a cycle the classifier reduced to an
     * empty necessary set. The ledger states the root as it is inferred: a primitive with
     * no parents. {@link #isAParentsUnchanged()} asserts the empty parent set for these.
     */
    private static final Set<UUID> DELIBERATELY_PARENTLESS = Set.of(
            UUID.fromString("7c21b6c5-cf11-5af9-893b-743f004c97f5"));
    private static final Set<Long> DELIBERATELY_PARENTLESS_BY_NID = new HashSet<>();

    /**
     * UUIDs of baseline components this set deliberately does not restate, so replay adds
     * no version to them; taken out of the set's source rather than retired, they are not
     * in a knowledge base assembled from the set alone. The legacy {@code STAMP pattern}, a
     * second description of a stamp's fields beside the stamp version pattern the code
     * binds ({@code EntityBinding.Stamp.Version}); and the seven legacy user-preference and
     * user-interface concepts the baseline filed as kinds of {@code User} (or, for the tree
     * table, as a model concept), once retired in place (IKE-Network/ike-issues#1124); and
     * {@code Field value field}, which said the same as {@code Semantic field field} and had no
     * definition (IKE-Network/ike-issues#1468, row KC1; KEC 2026-12-12).
     * {@link #notRestatedComponentsAreLeftToTheBaseline()} holds that the set adds nothing
     * to them and attaches nothing to them.
     */
    private static final Set<UUID> DELIBERATELY_NOT_RESTATED = Set.of(
            UUID.fromString("9fd67fee-abf9-551d-9d0e-76a4b1e8b4ee"),  // STAMP pattern (legacy)
            UUID.fromString("12131382-1535-5a77-928b-6eacad221ea2"),  // Path for user (SOLOR)
            UUID.fromString("6167efcb-50e8-534d-9827-fdd60b02ae00"),  // Order for concept attachments (SOLOR)
            UUID.fromString("69ee3f13-e2ba-5a96-9b91-5eecfad8e587"),  // Order for description attachments (SOLOR)
            UUID.fromString("c8fd4f1b-d842-5245-9a7d-a58dc0ac1c11"),  // Module for user (SOLOR)
            UUID.fromString("abcb0946-20e1-5483-8469-3e8fa0ce20c4"),  // Order for axiom attachments (SOLOR)
            UUID.fromString("5e77558d-97d0-52b6-adf0-d54beb97b3a6"),  // KOMET user list (SOLOR)
            UUID.fromString("1655edd8-7b73-52c5-98b0-263d1ab3a90b"),  // Concept details tree table (SOLOR)
            UUID.fromString("7e4a96fc-0522-4d74-a7d1-ca74be3bc236")); // Field value field
    private static final Set<Long> DELIBERATELY_NOT_RESTATED_BY_NID = new HashSet<>();

    /**
     * UUIDs of pre-existing concepts whose declared stated parent deliberately diverges
     * from the baseline artifact — each written in place at its section declaration —
     * mapped to the expected post-replay isA parent's own UUID.
     * {@link #isAParentsUnchanged()} asserts against the single new parent for exactly
     * these nids, instead of the pre-replay snapshot every other component is held to.
     * First entry: {@code Dynamic column data types (SOLOR)} under {@code Legacy}
     * (IKE-Network/ike-issues#880 follow-up, #894). The IKE-Network/ike-issues#950 sweep
     * adds the repaired {@code Directed graph} under the minted {@code Graph}, and eight
     * more Legacy occupants: application machinery and association concepts the baseline
     * had filed as kinds of {@code User} (or, for the tree table, as a model concept).
     * Seven of those eight are no longer in the set's source (see
     * {@link #DELIBERATELY_NOT_RESTATED}); {@code Starter Data Authoring} stays under Legacy,
     * being the meaning of both base-model membership patterns.
     */
    private static final Map<UUID, UUID> DELIBERATELY_REPARENTED_ISA = Map.ofEntries(
            // The query-operator naming discipline (IKE-Network/ike-issues#1089): the inherited
            // And becomes the EL++ instance of the minted Generic AND, and the two non-operator
            // vertex kinds filed under Connective operator move to the minted Logical
            // expression vertex. Minted identities derive from their birth FQNs.
            Map.entry(UUID.fromString("fa113d51-07d2-587c-8930-0bce207d506d"), // EL++ AND (SOLOR)
                    Ike.SET.uuidFor("Generic AND (IkeFoundation)")),
            Map.entry(UUID.fromString("e89148c7-4fe2-52f8-abb9-6a53605d20cb"), // Concept reference (SOLOR)
                    Ike.SET.uuidFor("Logical expression vertex (IkeFoundation)")),
            Map.entry(UUID.fromString("e7271c01-6ed4-5240-963f-34d1f24153b0"), // Definition root (SOLOR)
                    Ike.SET.uuidFor("Logical expression vertex (IkeFoundation)")),
            Map.entry(UUID.fromString("61da7e50-f606-5ba0-a0df-83fd524951e7"), // Dynamic column data types (SOLOR)
                    UUID.fromString("e06c87d2-0831-5548-b5c1-24dc0501a7de")),  // Legacy (IkeFoundation)
            Map.entry(UUID.fromString("47a787a7-bdce-528d-bfcc-fde1add8d599"), // Directed graph
                    UUID.fromString("da454dbd-ed6e-55cf-af5a-0d51b40d7640")),  // Graph (IkeFoundation)
            Map.entry(UUID.fromString("070deb74-acc5-46bf-b9c6-eaee1b58ef52"), // Starter Data Authoring (SOLOR)
                    UUID.fromString("e06c87d2-0831-5548-b5c1-24dc0501a7de")),  // Legacy (IkeFoundation)
            // The two-parent root (IKE-Network/ike-issues#952): organization concepts
            // leave the root — only Model concept and domain content remain.
            Map.entry(UUID.fromString("72765109-6b53-3814-9b05-34ebddd16592"), // Object (SOLOR)
                    UUID.fromString("7bbd4210-381c-11e7-9598-0800200c9a66")),  // Model concept (SOLOR)
            Map.entry(UUID.fromString("3fe77951-58c9-51b3-8e7e-65edcf7ace0a"), // Annotation type (SOLOR)
                    UUID.fromString("7bbd4210-381c-11e7-9598-0800200c9a66")),
            Map.entry(UUID.fromString("3415a972-7850-57cd-aa86-a572ca1c2ceb"), // Creative Commons BY license (SOLOR)
                    UUID.fromString("199756cd-f114-5116-bb44-c5388fcd3a65"))   // License (IkeFoundation)
    );
    private static final Map<Long, Long> DELIBERATELY_REPARENTED_ISA_BY_NID = new HashMap<>();

    /**
     * UUIDs of pre-existing concepts whose stated definition deliberately stops being
     * the simple is-a shape (IKE-Network/ike-issues#950, settled: machinery and
     * definitional use): each now states {@code NecessarySet(And(ConceptAxiom(parent),
     * SomeRole(Part of, parent)))} — the is-a placement plus the partonomy the placement
     * abbreviates, in the part-to-whole direction EL++ supports — mapped to that parent's
     * UUID. {@code AxiomDecompiler} reports these as not-simple, so
     * {@link #isAParentsUnchanged()} skips them and
     * {@link #roleBearingReparentsStateIsAAndPartOf()} asserts the full expected shape.
     * The coordinate-dimension entries point at their per-coordinate properties family;
     * the family roots point at {@code View coordinate model}; {@code Part of} is
     * transitive, so dimension ∘ family → model composes during classification.
     */
    private static final Map<UUID, UUID> DELIBERATELY_ROLE_BEARING_ISA = Map.ofEntries(
            Map.entry(UUID.fromString("ab41a788-8a83-5452-8dc0-2d8375e0bfe6"), // ImmutableCoordinate Properties (SOLOR)
                    UUID.fromString("f83c63a3-6d1d-55bf-a0ab-759079023592")),  // View coordinate model (IkeFoundation)
            Map.entry(UUID.fromString("ea1a52f7-0305-5487-8766-e846330f167a"), // Language coordinate properties (SOLOR)
                    UUID.fromString("f83c63a3-6d1d-55bf-a0ab-759079023592")),
            Map.entry(UUID.fromString("1fa63819-5ac1-5938-95b1-47871a5f2b17"), // Logic coordinate properties (SOLOR)
                    UUID.fromString("f83c63a3-6d1d-55bf-a0ab-759079023592")),
            Map.entry(UUID.fromString("ec41e427-f009-5e45-a643-6dc658d63d83"), // Path coordinate properties (SOLOR)
                    UUID.fromString("f83c63a3-6d1d-55bf-a0ab-759079023592")),
            Map.entry(UUID.fromString("bf69c4f1-95c9-5956-a10a-d3ba9276c019"), // Modules for stamp coordinate (SOLOR)
                    UUID.fromString("0edae285-236b-5e13-90a1-2eb7db9d2879")),  // Stamp coordinate properties (IkeFoundation)
            Map.entry(UUID.fromString("ddeda759-e89c-5186-aa40-d63070756ab4"), // Module preference order for stamp coordinate (SOLOR)
                    UUID.fromString("0edae285-236b-5e13-90a1-2eb7db9d2879")),
            Map.entry(UUID.fromString("f56ef2df-6758-5271-a587-317a4fed6c2e"), // Module preference list for stamp coordinate (SOLOR)
                    UUID.fromString("0edae285-236b-5e13-90a1-2eb7db9d2879")),
            Map.entry(UUID.fromString("3fe047f0-33b0-5254-91c2-43e65f90d30b"), // Module exclusion set for stamp coordinate (SOLOR)
                    UUID.fromString("0edae285-236b-5e13-90a1-2eb7db9d2879")),
            Map.entry(UUID.fromString("23f69f6f-a502-5876-a835-2b1b4d5ce91e"), // Allowed states for stamp coordinate (SOLOR)
                    UUID.fromString("0edae285-236b-5e13-90a1-2eb7db9d2879")),
            Map.entry(UUID.fromString("4fda23b8-b016-5d2a-97d5-7ff779d60701"), // Author for stamp coordinate (SOLOR)
                    UUID.fromString("0edae285-236b-5e13-90a1-2eb7db9d2879")),
            Map.entry(UUID.fromString("31173582-a49d-51c6-813f-f42d0976aaea"), // Position on path (SOLOR)
                    UUID.fromString("0edae285-236b-5e13-90a1-2eb7db9d2879")),
            Map.entry(UUID.fromString("337e93ba-531b-59a4-8153-57dca00e58d2"), // Author for edit coordinate (SOLOR)
                    UUID.fromString("1f4586fd-9782-5a00-8204-71e2ba782a66")),  // Edit coordinate properties (IkeFoundation)
            Map.entry(UUID.fromString("2110c10c-9174-55aa-8ffe-91650c77d0b3"), // Path options for edit coordinate (SOLOR)
                    UUID.fromString("1f4586fd-9782-5a00-8204-71e2ba782a66")),
            Map.entry(UUID.fromString("e83d322c-e275-5392-a5db-1de5fe98acb5"), // Default module for edit coordinate (SOLOR)
                    UUID.fromString("1f4586fd-9782-5a00-8204-71e2ba782a66")),
            Map.entry(UUID.fromString("19305aff-95d9-55d9-b015-825cc68eadc7"), // Module options for edit coordinate (SOLOR)
                    UUID.fromString("1f4586fd-9782-5a00-8204-71e2ba782a66")),
            Map.entry(UUID.fromString("349cfd1d-10fd-5f8d-a0a5-d5ef0932b4da"), // Destination module for edit coordinate (SOLOR)
                    UUID.fromString("1f4586fd-9782-5a00-8204-71e2ba782a66")),
            Map.entry(UUID.fromString("db124d3b-c1bb-530e-8fd4-577f570355be"), // Promotion Path for Edit Coordinate (SOLOR)
                    UUID.fromString("1f4586fd-9782-5a00-8204-71e2ba782a66")),
            Map.entry(UUID.fromString("aef80e34-b2dd-5dca-a989-3e0ee2699be3"), // Description logic profile for logic coordinate (SOLOR)
                    UUID.fromString("1fa63819-5ac1-5938-95b1-47871a5f2b17")),  // Logic coordinate properties (SOLOR)
            Map.entry(UUID.fromString("cfd2a47e-8169-5e71-9122-d5b73efd990a"), // Stated pattern for logic coordinate
                    UUID.fromString("1fa63819-5ac1-5938-95b1-47871a5f2b17")),
            Map.entry(UUID.fromString("9ecf4d76-4346-5e5d-8316-bdff48a5c154"), // Inferred pattern for logic coordinate
                    UUID.fromString("1fa63819-5ac1-5938-95b1-47871a5f2b17")),
            Map.entry(UUID.fromString("16486419-5d1c-574f-bde6-21910ad66f44"), // Concept pattern for logic coordinate
                    UUID.fromString("1fa63819-5ac1-5938-95b1-47871a5f2b17")),
            Map.entry(UUID.fromString("4b90e89d-2a0e-5ca3-8ae5-7498d148a9d2"), // Classifier for logic coordinate (SOLOR)
                    UUID.fromString("1fa63819-5ac1-5938-95b1-47871a5f2b17")),
            Map.entry(UUID.fromString("862cc189-bbcb-51a0-89a4-16e1854be247"), // Root for logic coordinate (SOLOR)
                    UUID.fromString("1fa63819-5ac1-5938-95b1-47871a5f2b17")),
            Map.entry(UUID.fromString("1cdacc80-0dea-580f-a77b-8a6b273eb673"), // Digraph for logic coordinate (SOLOR)
                    UUID.fromString("1fa63819-5ac1-5938-95b1-47871a5f2b17")),
            Map.entry(UUID.fromString("b0ad4d77-e1bc-5fd1-922e-5fad675e9bfd"), // Language specification for language coordinate (SOLOR)
                    UUID.fromString("ea1a52f7-0305-5487-8766-e846330f167a")),  // Language coordinate properties (SOLOR)
            Map.entry(UUID.fromString("f36e7ca6-34a2-58b5-8b25-736457515f9c"), // Module preference list for language coordinate (SOLOR)
                    UUID.fromString("ea1a52f7-0305-5487-8766-e846330f167a")),
            Map.entry(UUID.fromString("38e0c7b8-1e33-56a2-9eb2-ee20c4960684"), // Language nid for language coordinate (SOLOR)
                    UUID.fromString("ea1a52f7-0305-5487-8766-e846330f167a")),
            Map.entry(UUID.fromString("44c7eab6-fdb8-5427-9d7a-52ab63f7a6f9"), // Description type preference list for language coordinate (SOLOR)
                    UUID.fromString("ea1a52f7-0305-5487-8766-e846330f167a")),
            Map.entry(UUID.fromString("748e073c-fea7-58dd-8aa3-f18fdd82ddfc"), // Path for path coordinate (SOLOR)
                    UUID.fromString("ec41e427-f009-5e45-a643-6dc658d63d83")),  // Path coordinate properties (SOLOR)
            Map.entry(UUID.fromString("f33e1668-34dd-53dd-8728-31b29934b482"), // Path origins for stamp path (SOLOR)
                    UUID.fromString("ec41e427-f009-5e45-a643-6dc658d63d83")),
            Map.entry(UUID.fromString("347cd3f2-8130-5032-8960-091e194e9afe"), // Vertex state set (SOLOR)
                    UUID.fromString("cf2a4bd3-aff4-50a5-8741-7b18e77860c9")),  // Navigation coordinate properties (IkeFoundation)
            Map.entry(UUID.fromString("e973f077-a99d-59e6-b7bd-804e87e0e639"), // Vertex sort (SOLOR)
                    UUID.fromString("cf2a4bd3-aff4-50a5-8741-7b18e77860c9")),
            Map.entry(UUID.fromString("fc965c5d-ad17-555e-bcb5-b78fd45c8c5f"), // Navigation concept set (SOLOR)
                    UUID.fromString("cf2a4bd3-aff4-50a5-8741-7b18e77860c9")),
            // The STAMP dimension families (IKE-Network/ike-issues#952): is-a Model
            // concept, part of the STAMP whole (see DELIBERATELY_PART_OF_WHOLE).
            Map.entry(UUID.fromString("f7495b58-6630-3499-a44e-2052b5fcf06c"), // Author
                    UUID.fromString("7bbd4210-381c-11e7-9598-0800200c9a66")),  // Model concept (SOLOR)
            Map.entry(UUID.fromString("40d1c869-b509-32f8-b735-836eac577a67"), // Module
                    UUID.fromString("7bbd4210-381c-11e7-9598-0800200c9a66")),
            Map.entry(UUID.fromString("4459d8cf-5a6f-3952-9458-6d64324b27b7"), // Path
                    UUID.fromString("7bbd4210-381c-11e7-9598-0800200c9a66")),
            Map.entry(UUID.fromString("10b873e2-8247-5ab5-9dec-4edef37fc219"), // Status value
                    UUID.fromString("7bbd4210-381c-11e7-9598-0800200c9a66"))
    );
    private static final Map<Long, Long> DELIBERATELY_ROLE_BEARING_ISA_BY_NID = new HashMap<>();

    /**
     * Overrides of the partOf whole for role-bearing reparents whose whole is NOT the
     * is-a parent: the STAMP dimension families are kinds of model concept but parts of
     * the STAMP tuple (IKE-Network/ike-issues#952). Absent an entry, the whole defaults
     * to the is-a parent (the coordinate-family shape, IKE-Network/ike-issues#950).
     */
    private static final Map<UUID, UUID> DELIBERATELY_PART_OF_WHOLE = Map.of(
            UUID.fromString("f7495b58-6630-3499-a44e-2052b5fcf06c"), // Author
            UUID.fromString("3f93c9fb-48c9-53e2-a3e7-a7ae39311b97"), // STAMP (IkeFoundation)
            UUID.fromString("40d1c869-b509-32f8-b735-836eac577a67"), // Module
            UUID.fromString("3f93c9fb-48c9-53e2-a3e7-a7ae39311b97"),
            UUID.fromString("4459d8cf-5a6f-3952-9458-6d64324b27b7"), // Path
            UUID.fromString("3f93c9fb-48c9-53e2-a3e7-a7ae39311b97"),
            UUID.fromString("10b873e2-8247-5ab5-9dec-4edef37fc219"), // Status value
            UUID.fromString("3f93c9fb-48c9-53e2-a3e7-a7ae39311b97")
    );
    private static final Map<Long, Long> DELIBERATELY_PART_OF_WHOLE_BY_NID = new HashMap<>();

    /**
     * {@code Part of (SOLOR)} — the one pre-existing concept whose stated definition
     * deliberately becomes property-shaped (IKE-Network/ike-issues#950): a
     * {@code PropertySet} whose And carries {@code Role type} (a super-role edge — the
     * role-hierarchy analog of a parent) and {@code Transitive Feature} (the concept
     * {@code ElkSnomedDataBuilder} reads to mark the role transitive). Skipped by
     * {@link #isAParentsUnchanged()}; asserted by {@link #partOfIsATransitiveRoleType()}.
     */
    private static final UUID PART_OF_UUID = UUID.fromString("b4c3f6f9-6937-30fd-8412-d0c77f8a7f73");
    private static final UUID ROLE_TYPE_UUID = UUID.fromString("76320274-be2a-5ba0-b3e8-e6d2e383ee6a");
    private static final UUID TRANSITIVE_FEATURE_UUID = UUID.fromString("53f866d0-fd61-5c85-a16c-150bd619a0ac");

    /**
     * UUIDs of the three upstream placeholder seed semantics on {@code Default Data
     * Concept} — a GB-dialect and a US-dialect semantic whose field value is the
     * {@code Blank Concept} placeholder, and an identifier semantic ("Default Data -
     * Identifier Value") — that the upstream baseline contains but the ingest
     * deliberately does not adopt (pre-bronze editorial: the starter set is
     * pre-release, so erroneous seeds are simply never created;
     * IKE-Network/ike-issues#887). This class loads the baseline into the same store
     * the ledger then replays into, so the seeds are necessarily <em>present</em> here
     * (empirically confirmed: the baseline itself carries them); what the ingest
     * controls is adoption — the replay must add no version, no IKE provenance, on top
     * of the untouched baseline chronologies. The version-count assertions cover
     * concepts and patterns only, so this semantic-level deviation gets its own
     * assertion: {@link #notAdoptedSeedSemanticsAreNeverAuthored()}, against the
     * pre-replay counts snapshotted in {@link #NOT_ADOPTED_SEED_VERSIONS_BEFORE}.
     */
    private static final Set<UUID> DELIBERATELY_NOT_ADOPTED_SEMANTIC_UUIDS = Set.of(
            UUID.fromString("17c5b61f-e121-4c54-9eb3-e106f3983417"), // GB dialect seed
            UUID.fromString("8b7b452c-6de1-47b8-81fb-2e4cf58ca213"), // identifier seed
            UUID.fromString("92548331-a460-4bdb-aa32-7162f2fb4f0d")  // US dialect seed
    );
    private static final Map<UUID, Integer> NOT_ADOPTED_SEED_VERSIONS_BEFORE = new HashMap<>();

    @BeforeAll
    static void loadAndSnapshot() throws Exception {
        CachingService.clearAll();
        ServiceProperties.set(ServiceKeys.DATA_STORE_ROOT, Files.createTempDirectory("ike-fidelity").toFile());
        PrimitiveData.selectControllerByName("Load Memory-Only 64-bit Store");
        PrimitiveData.start();
        File baseline = Path.of("target", "data", "tinkar-starter-data-unreasoned-pb.zip").toFile();
        new LoadEntitiesFromProtobufFile(baseline).compute();

        for (UUID uuid : DELIBERATELY_NOT_ADOPTED_SEMANTIC_UUIDS) {
            // expectSemantic doubles as a baseline-presence check: the seeds must come
            // from the upstream baseline, and only from there (IKE-Network/ike-issues#887).
            NOT_ADOPTED_SEED_VERSIONS_BEFORE.put(uuid,
                    EntityHandle.get(PrimitiveData.nid(uuid)).expectSemantic().versions().size());
        }

        calculator = Calculators.Stamp.DevelopmentLatestActiveOnly();
        languageCalculator = Calculators.Language.UsEnglishFullyQualifiedName(calculator.stampCoordinate());

        int[] conceptCount = {0};
        EntityService.get().forEachConceptEntity(concept -> {
            conceptCount[0]++;
            long nid = concept.nid();
            languageCalculator.getFullyQualifiedNameText(EntityProxy.Concept.make(nid))
                    .ifPresent(fqn -> FQN_BEFORE.put(nid, fqn));
            IS_A_PARENTS_BEFORE.put(nid, latestIsAParents(nid));
            VERSION_COUNT_BEFORE.put(nid, EntityHandle.get(nid).expectConcept().versions().size());
            if (hasAmbiguousAxiomHistory(nid)) {
                HISTORICALLY_AMBIGUOUS_AXIOM_NIDS.add(nid);
            }
        });
        conceptsBefore = conceptCount[0];

        int[] patternCount = {0};
        EntityService.get().forEachPatternEntity(pattern -> {
            patternCount[0]++;
            VERSION_COUNT_BEFORE.put(pattern.nid(),
                    EntityHandle.get(pattern.nid()).expectPattern().versions().size());
        });
        patternsBefore = patternCount[0];

        BASELINE_STAMP_NIDS.addAll(versionStampNids());

        if (!HISTORICALLY_AMBIGUOUS_AXIOM_NIDS.isEmpty()) {
            System.out.println("FoundationFidelityIT: " + HISTORICALLY_AMBIGUOUS_AXIOM_NIDS.size()
                    + " component(s) excluded from isAParentsUnchanged (ambiguous axiom history, see"
                    + " HISTORICALLY_AMBIGUOUS_AXIOM_NIDS javadoc): "
                    + HISTORICALLY_AMBIGUOUS_AXIOM_NIDS.stream().map(FQN_BEFORE::get).toList());
        }

        // The real, compiled, committed source — not a temp-dir stand-in.
        new IkeSource().compose().write();

        // The starter set is on the Primordial path, at Inception, so there its versions are
        // the latest: what it says is read on that path. The baseline also has 410 versions on
        // the Development path, IKM's edits of June to August 2025. A view on the Development
        // path reads those before anything on the Primordial path, whatever the times, and for
        // 14 of the concepts this set renames it reads the baseline's fully qualified name.
        // That is a store with both sets in it; a knowledge base built on this set alone has
        // one version of each, and every path reads it.
        calculator = StampCalculatorWithCache.getCalculator(StampCoordinateRecord.make(StateSet.ACTIVE,
                StampPositionRecord.make(Long.MAX_VALUE, KernelConcept.PRIMORDIAL_PATH.nid()), LongIds.set.empty()));
        languageCalculator = Calculators.Language.UsEnglishFullyQualifiedName(calculator.stampCoordinate());

        resolveDeliberateExceptions();
    }

    /**
     * Turns the deliberate-exception registries, kept by UUID, into nids. It runs after the
     * replay because some entries name concepts the set mints, which the baseline alone does
     * not hold, and the store mints no nid for a UUID it has never seen.
     */
    private static void resolveDeliberateExceptions() {
        for (Map.Entry<UUID, String> entry : DELIBERATELY_RENAMED_FQNS.entrySet()) {
            DELIBERATELY_RENAMED_FQNS_BY_NID.put(PrimitiveData.nid(entry.getKey()), entry.getValue());
        }
        for (Map.Entry<UUID, UUID> entry : DELIBERATELY_REPARENTED_ISA.entrySet()) {
            DELIBERATELY_REPARENTED_ISA_BY_NID.put(
                    PrimitiveData.nid(entry.getKey()), PrimitiveData.nid(entry.getValue()));
        }
        for (UUID uuid : DELIBERATELY_PARENTLESS) {
            DELIBERATELY_PARENTLESS_BY_NID.add(PrimitiveData.nid(uuid));
        }
        for (UUID uuid : DELIBERATELY_NOT_RESTATED) {
            DELIBERATELY_NOT_RESTATED_BY_NID.add(PrimitiveData.nid(uuid));
        }
        for (Map.Entry<UUID, UUID> entry : DELIBERATELY_ROLE_BEARING_ISA.entrySet()) {
            DELIBERATELY_ROLE_BEARING_ISA_BY_NID.put(
                    PrimitiveData.nid(entry.getKey()), PrimitiveData.nid(entry.getValue()));
        }
        for (Map.Entry<UUID, UUID> entry : DELIBERATELY_PART_OF_WHOLE.entrySet()) {
            DELIBERATELY_PART_OF_WHOLE_BY_NID.put(
                    PrimitiveData.nid(entry.getKey()), PrimitiveData.nid(entry.getValue()));
        }
    }

    @AfterAll
    static void stop() {
        PrimitiveData.stop();
    }

    /**
     * Every stamp nid any concept, pattern, or semantic version in the store references.
     * Every stamp the replay writes carries at least one content version, so the
     * difference between the post-replay and baseline snapshots of this set is exactly
     * the set of replay-introduced stamps (IKE-Network/ike-issues#894).
     *
     * @return the stamp nids in use by content versions
     */
    private static Set<Long> versionStampNids() {
        Set<Long> stampNids = new HashSet<>();
        EntityService.get().forEachConceptEntity(concept -> {
            for (EntityVersion version : concept.versions()) {
                stampNids.add(version.stampNid());
            }
        });
        EntityService.get().forEachPatternEntity(pattern -> {
            for (EntityVersion version : pattern.versions()) {
                stampNids.add(version.stampNid());
            }
        });
        EntityService.get().forEachEntity(entity -> {
            if (entity instanceof SemanticEntity<?> semantic) {
                for (Object versionObj : semantic.versions()) {
                    stampNids.add(((SemanticEntityVersion) versionObj).stampNid());
                }
            }
        });
        return stampNids;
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

    /** Whether any of this component's raw stated-axiom semantic versions (not just
     * calculator-latest) resolve to more than one distinct (simpleIsA, parents) shape. */
    private static boolean hasAmbiguousAxiomHistory(long componentNid) {
        Set<Object> distinctShapes = new HashSet<>();
        for (SemanticEntity<?> axioms : EntityService.get()
                .semanticsForComponentOfPattern(componentNid, KernelPattern.EL_PLUS_PLUS_STATED_AXIOMS_PATTERN.nid()).toList()) {
            for (Object versionObj : axioms.versions()) {
                dev.ikm.tinkar.entity.SemanticEntityVersion version =
                        (dev.ikm.tinkar.entity.SemanticEntityVersion) versionObj;
                DiTreeEntity tree = (DiTreeEntity) version.fieldValues().get(0);
                AxiomDecompiler.Result result = AxiomDecompiler.decompile(tree);
                distinctShapes.add(result.simpleIsA()
                        ? Set.copyOf(result.parents().stream().map(p -> p.nid()).toList())
                        : "not-simple");
            }
        }
        return distinctShapes.size() > 1;
    }

    @Test
    @DisplayName("Every pre-existing component's FQN text is unchanged after replay"
            + " — except DELIBERATELY_RENAMED_FQNS, which get their new, expected text")
    void fqnTextUnchanged() {
        for (Map.Entry<Long, String> entry : FQN_BEFORE.entrySet()) {
            long nid = entry.getKey();
            String fqnAfter = languageCalculator.getFullyQualifiedNameText(EntityProxy.Concept.make(nid))
                    .orElseThrow(() -> new AssertionError("FQN disappeared for nid " + nid));
            String expected = DELIBERATELY_RENAMED_FQNS_BY_NID.getOrDefault(nid, entry.getValue());
            assertEquals(expected, fqnAfter, "FQN drifted for nid " + nid);
        }
    }

    @Test
    @DisplayName("Every concept and pattern in the replayed store carries a fully qualified name")
    void everyComponentCarriesAFullyQualifiedName() {
        // A component without one cannot be named in the language coordinates that prefer
        // it, nor declared by the ledger generator; 63 expression-language concepts once
        // lost theirs when a generic keyword description suppressed the derived FQN.
        List<String> missing = new ArrayList<>();
        EntityService.get().forEachConceptEntity(concept -> {
            if (languageCalculator.getFullyQualifiedNameText(concept.nid()).isEmpty()) {
                missing.add("concept " + PrimitiveData.text(concept.nid()));
            }
        });
        EntityService.get().forEachPatternEntity(pattern -> {
            if (languageCalculator.getFullyQualifiedNameText(pattern.nid()).isEmpty()) {
                missing.add("pattern " + PrimitiveData.text(pattern.nid()));
            }
        });
        assertEquals(List.of(), missing, "components without a fully qualified name");
    }

    @Test
    @DisplayName("Every pre-existing component's latest isA parent set is unchanged after replay"
            + " (except components with ambiguous axiom history, see HISTORICALLY_AMBIGUOUS_AXIOM_NIDS,"
            + " and DELIBERATELY_REPARENTED_ISA, which get their new, expected parent)")
    void isAParentsUnchanged() {
        long partOfNid = PrimitiveData.nid(PART_OF_UUID);
        for (Map.Entry<Long, Set<Long>> entry : IS_A_PARENTS_BEFORE.entrySet()) {
            long nid = entry.getKey();
            if (HISTORICALLY_AMBIGUOUS_AXIOM_NIDS.contains(nid)) {
                continue;
            }
            if (DELIBERATELY_ROLE_BEARING_ISA_BY_NID.containsKey(nid) || nid == partOfNid) {
                // Deliberately no longer simple is-a (IKE-Network/ike-issues#950) —
                // asserted shape-exactly by roleBearingReparentsStateIsAAndPartOf() and
                // partOfIsATransitiveRoleType().
                continue;
            }
            if (DELIBERATELY_PARENTLESS_BY_NID.contains(nid)) {
                assertEquals(Set.of(), latestIsAParents(nid),
                        "deliberately parentless nid " + nid + " states a parent (IKE-Network/ike-issues#1124)");
                continue;
            }
            Long newParentNid = DELIBERATELY_REPARENTED_ISA_BY_NID.get(nid);
            Set<Long> expected = newParentNid != null ? Set.of(newParentNid) : entry.getValue();
            assertEquals(expected, latestIsAParents(nid), "isA parents drifted for nid " + nid);
        }
    }

    /** The latest stated-axiom trees for a component (normally exactly one). */
    private static List<DiTreeEntity> latestStatedTrees(long componentNid) {
        List<DiTreeEntity> trees = new ArrayList<>();
        calculator.forEachSemanticVersionForComponentOfPattern(
                EntityProxy.Concept.make(componentNid),
                KernelPattern.EL_PLUS_PLUS_STATED_AXIOMS_PATTERN,
                (semanticVersion, entityVersion, patternVersion) ->
                        trees.add((DiTreeEntity) semanticVersion.fieldValues().get(0)));
        return trees;
    }

    /** Successor vertices of {@code parent} whose meaning is {@code meaning}. */
    private static List<EntityVertex> childrenWithMeaning(DiTreeEntity tree, EntityVertex parent,
                                                          LogicalAxiomSemantic meaning) {
        List<EntityVertex> result = new ArrayList<>();
        tree.successors(parent.vertexIndex()).forEach(childIndex -> {
            EntityVertex child = tree.vertex(childIndex);
            if (child.getMeaningNid() == meaning.nid) {
                result.add(child);
            }
        });
        return result;
    }

    @Test
    @DisplayName("Role-bearing reparents state exactly is-a(parent) AND SomeRole(Part of, parent)"
            + " — the #950 partonomy shape, textual and logical definitions consistent")
    void roleBearingReparentsStateIsAAndPartOf() {
        long partOfNid = PrimitiveData.nid(PART_OF_UUID);
        for (Map.Entry<Long, Long> entry : DELIBERATELY_ROLE_BEARING_ISA_BY_NID.entrySet()) {
            long nid = entry.getKey();
            long parentNid = entry.getValue();
            List<DiTreeEntity> trees = latestStatedTrees(nid);
            assertEquals(1, trees.size(), "expected exactly one stated tree for nid " + nid);
            DiTreeEntity tree = trees.getFirst();

            List<EntityVertex> sets = childrenWithMeaning(tree, tree.root(), LogicalAxiomSemantic.NECESSARY_SET);
            assertEquals(1, sets.size(), "expected one NecessarySet for nid " + nid);
            List<EntityVertex> ands = childrenWithMeaning(tree, sets.getFirst(), LogicalAxiomSemantic.AND);
            assertEquals(1, ands.size(), "expected one And for nid " + nid);
            EntityVertex and = ands.getFirst();

            List<EntityVertex> conceptAtoms = childrenWithMeaning(tree, and, LogicalAxiomSemantic.CONCEPT);
            assertEquals(1, conceptAtoms.size(), "expected one is-a ConceptAxiom for nid " + nid);
            ConceptFacade isAParent = conceptAtoms.getFirst().propertyFast(KernelConcept.CONCEPT_REFERENCE);
            assertEquals(parentNid, isAParent.nid(), "is-a parent drifted for nid " + nid);

            List<EntityVertex> roles = childrenWithMeaning(tree, and, LogicalAxiomSemantic.ROLE);
            assertEquals(1, roles.size(), "expected one Part of role for nid " + nid);
            EntityVertex role = roles.getFirst();
            ConceptFacade roleType = role.propertyFast(KernelConcept.ROLE_TYPE);
            assertEquals(partOfNid, roleType.nid(), "role type must be Part of for nid " + nid);
            List<EntityVertex> restrictions = childrenWithMeaning(tree, role, LogicalAxiomSemantic.CONCEPT);
            assertEquals(1, restrictions.size(), "expected one role restriction for nid " + nid);
            ConceptFacade whole = restrictions.getFirst().propertyFast(KernelConcept.CONCEPT_REFERENCE);
            long expectedWholeNid = DELIBERATELY_PART_OF_WHOLE_BY_NID.getOrDefault(nid, parentNid);
            assertEquals(expectedWholeNid, whole.nid(),
                    "partOf whole drifted for nid " + nid);
        }
    }

    @Test
    @DisplayName("Part of is a transitive role type: PropertySet(And(Role type, Transitive Feature))"
            + " — the shape ElkSnomedDataBuilder reads (IKE-Network/ike-issues#950) — and is stated"
            + " beneath Role type, so the stated hierarchy has one root (IKE-Network/ike-issues#1234)")
    void partOfIsATransitiveRoleType() {
        long partOfNid = PrimitiveData.nid(PART_OF_UUID);
        List<DiTreeEntity> trees = latestStatedTrees(partOfNid);
        assertEquals(1, trees.size(), "expected exactly one stated tree for Part of");
        DiTreeEntity tree = trees.getFirst();

        List<EntityVertex> propertySets = childrenWithMeaning(tree, tree.root(), LogicalAxiomSemantic.PROPERTY_SET);
        assertEquals(1, propertySets.size(), "Part of must carry exactly one PropertySet");
        assertTrue(childrenWithMeaning(tree, tree.root(), LogicalAxiomSemantic.NECESSARY_SET).isEmpty(),
                "Part of is a role type — its definition is property-shaped, not concept-shaped."
                        + " The reasoner refuses a definition that is both: a necessary set beside the"
                        + " property set fails the knowledge base's assembly. Role type, its super role,"
                        + " is its parent in the stated hierarchy the assembly derives"
                        + " (IKE-Network/ike-issues#1468, row IS1; IKE-Network/ike-issues#1234)");
        List<EntityVertex> ands = childrenWithMeaning(tree, propertySets.getFirst(), LogicalAxiomSemantic.AND);
        assertEquals(1, ands.size(), "expected one And under Part of's PropertySet");

        Set<Long> propertyConcepts = new HashSet<>();
        for (EntityVertex atom : childrenWithMeaning(tree, ands.getFirst(), LogicalAxiomSemantic.CONCEPT)) {
            ConceptFacade referenced = atom.propertyFast(KernelConcept.CONCEPT_REFERENCE);
            propertyConcepts.add(referenced.nid());
        }
        assertEquals(Set.of(PrimitiveData.nid(ROLE_TYPE_UUID), PrimitiveData.nid(TRANSITIVE_FEATURE_UUID)),
                propertyConcepts,
                "Part of's PropertySet must state exactly the Role type super-role and Transitive Feature");
    }

    @Test
    @DisplayName("Every pre-existing component gains exactly one (inception) version — a true merge:"
            + " pre-release, the ledger carries no revision layering (IKE-Network/ike-issues#894);"
            + " the deliberately not-restated legacy STAMP pattern alone gains none")
    void versionCountIncreasesByExactlyOne() {
        for (Map.Entry<Long, Integer> entry : VERSION_COUNT_BEFORE.entrySet()) {
            long nid = entry.getKey();
            if (DELIBERATELY_NOT_RESTATED_BY_NID.contains(nid)) {
                continue;
            }
            boolean isPattern = EntityHandle.get(nid).isPattern();
            int versionsAfter = isPattern
                    ? EntityHandle.get(nid).expectPattern().versions().size()
                    : EntityHandle.get(nid).expectConcept().versions().size();
            assertEquals(entry.getValue() + 1, versionsAfter,
                    "version count did not increase by exactly one for nid " + nid);
        }
    }

    @Test
    @DisplayName("A deliberately not-restated baseline component is left to the baseline: replay adds"
            + " no version to it and attaches nothing to it")
    void notRestatedComponentsAreLeftToTheBaseline() {
        assertFalse(DELIBERATELY_NOT_RESTATED_BY_NID.isEmpty(), "the registry resolves");
        for (long nid : DELIBERATELY_NOT_RESTATED_BY_NID) {
            int versionsAfter = EntityHandle.get(nid).isPattern()
                    ? EntityHandle.get(nid).expectPattern().versions().size()
                    : EntityHandle.get(nid).expectConcept().versions().size();
            assertEquals(VERSION_COUNT_BEFORE.get(nid), versionsAfter,
                    "replay added a version to not-restated nid " + nid);
            for (SemanticEntity<?> semantic : EntityService.get().semanticsForComponent(nid).toList()) {
                for (Object versionObj : semantic.versions()) {
                    assertTrue(BASELINE_STAMP_NIDS.contains(((SemanticEntityVersion) versionObj).stampNid()),
                            "replay attached a semantic version to not-restated nid " + nid);
                }
            }
        }
    }

    @Test
    @DisplayName("Replay introduces exactly the inception stamps: the foundation-module stamp and its"
            + " Defaults-module and AsciiDoc-module counterparts, all at the one declared inception time,"
            + " the platform's named inception instant (IKE-Network/ike-issues#894, #468)")
    void replayIntroducesExactlyTheInceptionStamps() {
        assertEquals(PrimitiveData.INCEPTION_EPOCH, Ike.INCEPTION.time(),
                "the pair's declared time is the platform's named inception instant, which"
                        + " renders as the word \"Inception\" on every surface (KEC ruling,"
                        + " IKE-Network/ike-issues#894)");
        assertTrue(Ike.INCEPTION.publicId().contains(UUID.fromString("770cba9b-6970-5a98-8049-e82383905086")),
                "the foundation inception tuple must derive the stamp identity the guide's"
                        + " badge-anatomy figure features — the tuple is part of the published"
                        + " knowledge-state");

        Set<Long> introduced = new HashSet<>(versionStampNids());
        introduced.removeAll(BASELINE_STAMP_NIDS);
        assertEquals(Set.of(PrimitiveData.nid(Ike.INCEPTION.publicId()),
                        PrimitiveData.nid(Ike.DEFAULTS_INCEPTION.publicId()),
                        PrimitiveData.nid(Ike.ASCIIDOC_INCEPTION.publicId())),
                introduced,
                "replay must write versions under exactly the three inception stamps — any other"
                        + " stamp means a working-day or revision layer survived the flatten"
                        + " (IKE-Network/ike-issues#894)");
    }

    @Test
    @DisplayName("Identity-exact ingest mints exactly the 3 hand-authored concepts (module, root, IKE Community), zero new patterns")
    void noUnexpectedNewComponents() {
        long[] conceptsAfter = {0};
        EntityService.get().forEachConceptEntity(concept -> conceptsAfter[0]++);
        long[] patternsAfter = {0};
        EntityService.get().forEachPatternEntity(pattern -> patternsAfter[0]++);
        assertEquals(conceptsBefore + INGEST_BOOTSTRAP_CONCEPTS + AUTHORED_CONTENT_CONCEPTS
                        + IMPORTED_CATALOG_CONCEPTS + ADOPTED_ESTABLISHED_CONCEPTS, conceptsAfter[0],
                "expected exactly " + INGEST_BOOTSTRAP_CONCEPTS + " identity-exact-ingest concepts (module,"
                        + " root, IKE Community) plus " + AUTHORED_CONTENT_CONCEPTS + " deliberately-authored"
                        + " new concepts (see AUTHORED_CONTENT_CONCEPTS,"
                        + " IKE-Network/ike-issues#880 and #885) plus " + IMPORTED_CATALOG_CONCEPTS
                        + " imported catalog concepts (see IMPORTED_CATALOG_CONCEPTS, #1104) plus "
                        + ADOPTED_ESTABLISHED_CONCEPTS + " adopted under established identities (see"
                        + " ADOPTED_ESTABLISHED_CONCEPTS) — no other minting");
        assertEquals(patternsBefore + AUTHORED_CONTENT_PATTERNS + IMPORTED_CATALOG_PATTERNS, patternsAfter[0],
                "identity-exact ingest mints no new patterns; the authoring passes deliberately mint "
                        + AUTHORED_CONTENT_PATTERNS + " (Taxonomy Field Constraint Pattern, Value-set Field"
                        + " Constraint Pattern, Starter Set Author Roster Pattern, Preferred Reviewer"
                        + " Pattern, Solor Concepts Pattern, Data Type Defaults Pattern, Prose element"
                        + " pattern, Expression Language Keyword Pattern, Construct Denotation Pattern,"
                        + " Literal Denotation Pattern, Construct Relation Pattern, CQL/ECL/EL++ Dialect"
                        + " Patterns)");
    }

    @Test
    @DisplayName("Export completes and accounts for every concept in the post-replay store")
    void exportReconciles() throws Exception {
        Path outFile = Files.createTempFile("ike-fidelity-export", ".zip");
        EntityCountSummary summary = new ExportEntitiesToProtobufFile(outFile.toFile(),
                new TemporalEntityAggregator(0L, Long.MAX_VALUE)).compute();
        long[] conceptsAfter = {0};
        EntityService.get().forEachConceptEntity(concept -> conceptsAfter[0]++);
        // A not-restated concept keeps only its baseline versions. The export takes a concept
        // that has a version in its window, so one whose baseline versions all predate the
        // window is left out, and one the baseline wrote inside the window is still taken.
        long notRestatedConcepts = DELIBERATELY_NOT_RESTATED_BY_NID.stream()
                .filter(nid -> !EntityHandle.get(nid).isPattern())
                .filter(nid -> EntityHandle.get(nid).expectConcept().versions().stream()
                        .noneMatch(version -> ((dev.ikm.tinkar.entity.EntityVersion) version).stamp().time() >= 0L))
                .count();
        assertTrue(summary.conceptCount() > 0, "export produced no concepts");
        assertEquals(conceptsAfter[0] - notRestatedConcepts, summary.conceptCount(),
                "export's concept count must reconcile with the post-replay store, less the"
                        + " not-restated concepts");
    }

    @Test
    @DisplayName("The three upstream placeholder seeds on Default Data Concept are never adopted"
            + " — replay adds no version to the untouched baseline chronologies"
            + " (IKE-Network/ike-issues#887)")
    void notAdoptedSeedSemanticsAreNeverAuthored() {
        for (Map.Entry<UUID, Integer> entry : NOT_ADOPTED_SEED_VERSIONS_BEFORE.entrySet()) {
            assertEquals(entry.getValue(),
                    EntityHandle.get(PrimitiveData.nid(entry.getKey())).expectSemantic().versions().size(),
                    "upstream placeholder seed semantic " + entry.getKey() + " gained a version"
                            + " from replay — the ingest must not adopt it (IKE-Network/ike-issues#887)");
        }
    }

    // ---------------------------------------------------- defaults and templates (#885)

    /**
     * Patterns whose semantics are a concept's own naming/axiom apparatus — the
     * descriptions and stated axioms every named concept carries, plus the curated
     * narrative prose the guide renders (IKE-Network/ike-issues#888). Attached to a
     * defaults/templates attachment concept they are that concept's foundation-module
     * terminology, not defaults/template content, so the module invariants exempt them:
     * the apparatus concepts stamp in the foundation module, and only default value and
     * template semantics stamp in the Defaults and templates module
     * (IKE-Network/ike-issues#885). A pattern attached to an attachment concept outside
     * this registry is defaults/template content and must obey the module invariants.
     *
     * @return the nids of the naming-apparatus patterns
     */
    private static Set<Long> namingApparatusPatternNids() {
        return Set.of(KernelPattern.DESCRIPTION_PATTERN.nid(),
                KernelPattern.EL_PLUS_PLUS_STATED_AXIOMS_PATTERN.nid(),
                // The Prose element pattern: DefaultsAndTemplatesSet authors a curated
                // narrative ABOUT Default value concept (a domain description of the
                // koncept, IKE-Network/ike-issues#888) — foundation-module terminology
                // exactly like its descriptions, never defaults/template content, so the
                // defaults-module content count below stays 2. Declared by
                // ProseElementSet since IKE-Network/ike-issues#937.
                ProseElementSet.PROSE_ELEMENT_PATTERN.nid());
    }

    /**
     * Resolves the nid of {@code Default value concept (IkeFoundation)} — the attachment
     * point every default value semantic references (IKE-Network/ike-issues#885).
     *
     * @return the attachment concept's nid in the post-replay store
     */
    private static long defaultValueConceptNid() {
        return PrimitiveData.nid(Ike.SET.uuidFor("Default value concept (IkeFoundation)"));
    }

    /**
     * Resolves the nid of {@code Defaults and templates module (IkeFoundation)} — the
     * module every defaults/template chronology lives and dies in
     * (IKE-Network/ike-issues#885).
     *
     * @return the module concept's nid in the post-replay store
     */
    private static long defaultsModuleNid() {
        return PrimitiveData.nid(Ike.SET.uuidFor("Defaults and templates module (IkeFoundation)"));
    }

    /**
     * The defaults/templates attachment concepts: {@code Default value concept} plus
     * every latest child of {@code Template concept} — the per-purpose template
     * attachment points, minted per purpose as each is needed
     * (IKE-Network/ike-issues#885).
     *
     * @return the attachment concepts' nids in the post-replay store
     */
    private static Set<Long> attachmentConceptNids() {
        Set<Long> attachments = new HashSet<>();
        attachments.add(defaultValueConceptNid());
        long templateConceptNid = PrimitiveData.nid(Ike.SET.uuidFor("Template concept (IkeFoundation)"));
        EntityService.get().forEachConceptEntity(concept -> {
            if (latestIsAParents(concept.nid()).contains(templateConceptNid)) {
                attachments.add(concept.nid());
            }
        });
        return attachments;
    }

    /**
     * Applies the consumer to every defaults/template content semantic in the store:
     * semantics attached to an attachment concept, naming apparatus excluded.
     *
     * @param consumer receives each defaults/template semantic
     */
    private static void forEachDefaultsOrTemplateSemantic(Consumer<SemanticEntity<?>> consumer) {
        Set<Long> attachments = attachmentConceptNids();
        Set<Long> namingApparatus = namingApparatusPatternNids();
        EntityService.get().forEachEntity(entity -> {
            if (entity instanceof SemanticEntity<?> semantic
                    && attachments.contains(semantic.referencedComponentNid())
                    && !namingApparatus.contains(semantic.patternNid())) {
                consumer.accept(semantic);
            }
        });
    }

    @Test
    @DisplayName("Every defaults/template semantic has all versions in the Defaults and templates"
            + " module — the live side of the live-and-die invariant (IKE-Network/ike-issues#885)")
    void defaultsAndTemplatesContentLivesWhollyInModule() {
        long moduleNid = defaultsModuleNid();
        long[] contentSemantics = {0};
        forEachDefaultsOrTemplateSemantic(semantic -> {
            contentSemantics[0]++;
            for (SemanticEntityVersion version : semantic.versions()) {
                assertEquals(moduleNid,
                        EntityHandle.get(version.stampNid()).expectStamp().moduleNid(),
                        "defaults/template semantic " + semantic.publicId()
                                + " has a version outside the Defaults and templates module");
            }
        });
        assertEquals(2, contentSemantics[0],
                "expected exactly two default value semantics as defaults/template content:"
                        + " the worked example (Preferred Reviewer Pattern,"
                        + " DefaultsAndTemplatesSet) and the sixteen-type loud-defaults tuple"
                        + " (Data Type Defaults Pattern, DataTypeDefaultsSet,"
                        + " IKE-Network/ike-issues#885)");
    }

    @Test
    @DisplayName("The Defaults and templates module holds only defaults/template semantics — the"
            + " die side of the live-and-die invariant (IKE-Network/ike-issues#885)")
    void defaultsModuleHoldsOnlyDefaultsAndTemplatesContent() {
        Set<Long> attachments = attachmentConceptNids();
        Set<Long> namingApparatus = namingApparatusPatternNids();
        long moduleNid = defaultsModuleNid();
        EntityService.get().forEachEntity(entity -> {
            if (!(entity instanceof SemanticEntity<?> semantic)) {
                return;
            }
            for (SemanticEntityVersion version : semantic.versions()) {
                if (EntityHandle.get(version.stampNid()).expectStamp().moduleNid() != moduleNid) {
                    continue;
                }
                assertTrue(attachments.contains(semantic.referencedComponentNid()),
                        "semantic " + semantic.publicId() + " has a version in the Defaults and"
                                + " templates module but references neither Default value concept"
                                + " nor a child of Template concept");
                assertFalse(namingApparatus.contains(semantic.patternNid()),
                        "naming-apparatus semantic " + semantic.publicId() + " (descriptions and"
                                + " stated axioms are foundation-module terminology) must not"
                                + " version in the Defaults and templates module");
            }
        });
        // The module holds only support *semantics* — no concept or pattern chronology
        // versions in it, ever: a concept is terminology, never a default.
        EntityService.get().forEachConceptEntity(concept -> {
            for (EntityVersion version : concept.versions()) {
                assertFalse(EntityHandle.get(version.stampNid()).expectStamp().moduleNid() == moduleNid,
                        "concept " + concept.publicId()
                                + " has a version in the Defaults and templates module");
            }
        });
        EntityService.get().forEachPatternEntity(pattern -> {
            for (EntityVersion version : pattern.versions()) {
                assertFalse(EntityHandle.get(version.stampNid()).expectStamp().moduleNid() == moduleNid,
                        "pattern " + pattern.publicId()
                                + " has a version in the Defaults and templates module");
            }
        });
    }

    @Test
    @DisplayName("At most one active defaults/template semantic per (pattern, attachment concept)"
            + " pair, under the computed singleSemanticUuid identity (IKE-Network/ike-issues#885)")
    void defaultValueIdentityIsComputedAndUnique() {
        Map<List<Long>, Integer> activePerPair = new HashMap<>();
        forEachDefaultsOrTemplateSemantic(semantic -> {
            if (!calculator.latestIsActive(semantic.nid())) {
                return;
            }
            activePerPair.merge(
                    List.of(semantic.patternNid(), semantic.referencedComponentNid()), 1, Integer::sum);
            UUID expected = UuidT5Generator.singleSemanticUuid(
                    EntityHandle.get(semantic.patternNid()).expectPattern().publicId(),
                    EntityHandle.get(semantic.referencedComponentNid()).expectConcept().publicId());
            assertEquals(List.of(expected), Arrays.asList(semantic.publicId().asUuidArray()),
                    "active defaults/template semantic " + semantic.publicId() + " must carry the"
                            + " computed singleSemanticUuid(pattern, attachment concept) identity");
        });
        for (Map.Entry<List<Long>, Integer> entry : activePerPair.entrySet()) {
            assertEquals(1, entry.getValue().intValue(),
                    "more than one active defaults/template semantic for the"
                            + " (pattern, attachment concept) pair " + entry.getKey());
        }
        long preferredReviewerPatternNid =
                PrimitiveData.nid(Ike.SET.uuidFor("Preferred Reviewer Pattern (IkeFoundation)"));
        assertTrue(activePerPair.containsKey(
                        List.of(preferredReviewerPatternNid, defaultValueConceptNid())),
                "the worked-example default value semantic for Preferred Reviewer Pattern is missing");
        long dataTypeDefaultsPatternNid =
                PrimitiveData.nid(Ike.SET.uuidFor("Data Type Defaults Pattern (IkeFoundation)"));
        assertTrue(activePerPair.containsKey(
                        List.of(dataTypeDefaultsPatternNid, defaultValueConceptNid())),
                "the sixteen-type default value semantic for Data Type Defaults Pattern is missing"
                        + " (IKE-Network/ike-issues#885)");
    }

    @Test
    @DisplayName("The Data Type Defaults tuple reads back with all sixteen decided loud defaults"
            + " — the store's byte round trip of every field data type (IKE-Network/ike-issues#885)")
    void dataTypeDefaultsTupleCarriesTheDecidedLoudDefaults() {
        UUID tupleUuid = UuidT5Generator.singleSemanticUuid(
                PublicIds.of(Ike.SET.uuidFor("Data Type Defaults Pattern (IkeFoundation)")),
                PublicIds.of(Ike.SET.uuidFor("Default value concept (IkeFoundation)")));
        SemanticEntity<?> tuple = EntityHandle.get(PrimitiveData.nid(tupleUuid)).expectSemantic();
        assertEquals(1, tuple.versions().size(), "the defaults tuple has exactly its one authored version");
        List<Object> values = tuple.versions().get(0).fieldValues().castToList();
        assertEquals(16, values.size(), "one field per ConceptToDataType-recognized data type");

        long uninitializedNid = PrimitiveData.nid(UUID.fromString("55f74246-0a25-57ac-9473-a788d08fb656"));
        assertEquals("UNINITIALIZED", values.get(0), "String default");
        assertEquals(uninitializedNid, ((EntityFacade) values.get(1)).nid(), "Component default");
        LongIdSet idSet = (LongIdSet) values.get(2);
        assertEquals(1, idSet.size(), "ComponentIdSet default is a singleton");
        assertTrue(idSet.contains(uninitializedNid), "ComponentIdSet default holds Uninitialized Component");
        LongIdList idList = (LongIdList) values.get(3);
        assertEquals(1, idList.size(), "ComponentIdList default is a singleton");
        assertEquals(uninitializedNid, idList.get(0), "ComponentIdList default holds Uninitialized Component");
        DiTreeEntity tree = (DiTreeEntity) values.get(4);
        assertEquals(1, tree.vertexMap().size(), "DiTree default is a single-vertex tree");
        assertEquals(uninitializedNid, tree.root().getMeaningNid(),
                "DiTree default's vertex means Uninitialized Component");
        DiGraphEntity<?> graph = (DiGraphEntity<?>) values.get(5);
        assertEquals(2, graph.vertexMap().size(), "DiGraph default has two vertices");
        assertEquals(0, graph.roots().size(), "DiGraph default is a pure cycle — no roots");
        assertEquals(uninitializedNid, graph.vertexMap().get(0).getMeaningNid(),
                "DiGraph default's first vertex means Uninitialized Component");
        assertEquals(uninitializedNid, graph.vertexMap().get(1).getMeaningNid(),
                "DiGraph default's second vertex means Uninitialized Component");
        assertEquals(1, graph.successorMap().get(0).getFirst(), "DiGraph default carries edge A → B");
        assertEquals(0, graph.successorMap().get(1).getFirst(), "DiGraph default carries edge B → A");
        assertEquals(uninitializedNid, ((EntityFacade) values.get(6)).nid(), "Concept default");
        assertEquals(PrimitiveData.nid(UUID.fromString("f600187f-94a9-4baf-8b44-46baba8d928a")),
                ((EntityFacade) values.get(7)).nid(),
                "Semantic default is Uninitialized Component's FQN description semantic");
        assertEquals(777_777_777, values.get(8), "Integer default is the nine-sevens sentinel");
        assertTrue(((Float) values.get(9)).isNaN(), "Float default is the native non-value NaN");
        assertEquals(Boolean.FALSE, values.get(10), "Boolean default is the flagged-compromise false");
        assertArrayEquals("UNINITIALIZED".getBytes(java.nio.charset.StandardCharsets.UTF_8),
                (byte[]) values.get(11), "ByteArray default is the loud String default in byte form");
        assertArrayEquals(new Object[]{"UNINITIALIZED"}, (Object[]) values.get(12),
                "Array default is the one-element loud array");
        assertEquals(PrimitiveData.PRE_INCEPTION_INSTANT, values.get(13),
                "Instant default is the pre-inception instant");
        assertEquals(777_777_777_777_777_777L, values.get(14),
                "Long default is the eighteen-sevens sentinel");
        assertEquals(new java.math.BigDecimal("777777777.777"), values.get(15),
                "Decimal default is the stretched-sevens decimal");
    }

    // ------------------------------------------------------------ field constraints (#890)

    @Test
    @DisplayName("Member match relation admission is a bijection: relation concepts (children of"
            + " Member match relation under the checking view) correspond one-to-one with the"
            + " service-loaded MemberMatchEvaluators (IKE-Network/ike-issues#890)")
    void memberMatchRelationsBijectServiceLoadedEvaluators() {
        long parentNid = PrimitiveData.nid(Ike.SET.uuidFor("Member match relation (IkeFoundation)"));
        Set<Long> relationNids = new HashSet<>();
        EntityService.get().forEachConceptEntity(concept -> {
            if (latestIsAParents(concept.nid()).contains(parentNid)) {
                relationNids.add(concept.nid());
            }
        });

        Set<Long> evaluatorRelationNids = new HashSet<>();
        for (MemberMatchEvaluator evaluator : PluggableService.load(MemberMatchEvaluator.class)) {
            assertTrue(evaluatorRelationNids.add(PrimitiveData.nid(evaluator.relation().publicId())),
                    "two service-loaded evaluators declare the same relation \""
                            + evaluator.relation().description() + "\" — dispatch would be ambiguous");
        }

        assertEquals(relationNids, evaluatorRelationNids,
                "the admission gate is a bijection: minting a relation concept without shipping its"
                        + " evaluator must fail, and shipping an evaluator without minting its relation"
                        + " must fail (IKE-Network/ike-issues#890)");
        // Today's admitted set is exactly Equal, on both sides. Grow this assertion
        // deliberately, in the same change that mints a new relation concept and ships
        // its evaluator — never separately.
        assertEquals(Set.of(PrimitiveData.nid(Ike.SET.uuidFor("Equal match relation (IkeFoundation)"))),
                relationNids, "exactly the Equal match relation is admitted today");
    }

    @Test
    @DisplayName("Every ledger-declared pattern's referenced-component meaning differs from every one"
            + " of its own field meanings — the Model-Feature pointer invariant"
            + " (IKE-Network/ike-issues#890)")
    void referencedComponentMeaningDiffersFromEveryFieldMeaning() {
        // Unconditional since IKE-Network/ike-issues#891: the four SOLOR-inherited
        // collisions (OWL Axiom Syntax, Identifier, Module origins, Path origins) were
        // fixed with distinct referenced-component meanings in PatternShapeRefinementSet,
        // and the exemption registry that pinned them is gone — no pattern may collide.
        Set<String> colliding = new HashSet<>();
        for (KnowledgeSet.Declaration declaration : Ike.SET.declarations()) {
            if (declaration.kind() != KnowledgeSet.Declaration.Kind.PATTERN) {
                continue;
            }
            long patternNid = PrimitiveData.nid(declaration.publicId());
            Latest<PatternEntityVersion> latest = calculator.latest(patternNid);
            if (!latest.isPresent()) {
                continue;
            }
            PatternEntityVersion version = latest.get();
            for (FieldDefinitionForEntity field : version.fieldDefinitions()) {
                if (field.meaningNid() == version.semanticMeaningNid()) {
                    colliding.add(declaration.publicId().idString());
                }
            }
        }
        assertEquals(Set.of(), colliding,
                "a pattern's referenced-component meaning must differ from every one of its own"
                        + " field meanings, so the Value-set field Model-Feature pointer — a field's"
                        + " meaning, or the referenced-component meaning for membership patterns — is"
                        + " unambiguous (IKE-Network/ike-issues#890, collisions fixed by"
                        + " IKE-Network/ike-issues#891)");
    }

    // ------------------------------------------------- meaning/purpose audit (#892)

    /**
     * Normalizes description text for the label-echo comparison: lowercase, alphanumeric
     * characters only — so "EL++ Stated terminological axioms" and "EL Stated
     * Terminological Axioms!" read as the same echo (IKE-Network/ike-issues#892).
     *
     * @param text the description text to normalize
     * @return the lowercase, alphanumeric-only form of {@code text}
     */
    private static String normalized(String text) {
        StringBuilder normalized = new StringBuilder(text.length());
        for (char c : text.toLowerCase(Locale.ROOT).toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                normalized.append(c);
            }
        }
        return normalized.toString();
    }

    @Test
    @DisplayName("Every ledger-declared pattern's latest version keeps meaning distinct from"
            + " purpose — for its referenced component and for every one of its fields"
            + " (IKE-Network/ike-issues#892)")
    void everyModelFeatureMeaningDiffersFromItsPurpose() {
        // Unconditional, no registry: the IKE-Network/ike-issues#880/#890/#891 passes
        // eliminated every meaning=purpose collapse, and this gate keeps them out.
        for (KnowledgeSet.Declaration declaration : Ike.SET.declarations()) {
            if (declaration.kind() != KnowledgeSet.Declaration.Kind.PATTERN) {
                continue;
            }
            long patternNid = PrimitiveData.nid(declaration.publicId());
            Latest<PatternEntityVersion> latest = calculator.latest(patternNid);
            if (!latest.isPresent()) {
                continue;
            }
            PatternEntityVersion version = latest.get();
            assertFalse(version.semanticMeaningNid() == version.semanticPurposeNid(),
                    "pattern " + declaration.publicId() + " collapses its referenced-component"
                            + " meaning and purpose into one concept — meaning names what kind of"
                            + " thing this is; purpose names why it is captured"
                            + " (IKE-Network/ike-issues#892)");
            for (FieldDefinitionForEntity field : version.fieldDefinitions()) {
                assertFalse(field.meaningNid() == field.purposeNid(),
                        "pattern " + declaration.publicId() + " field \"" + field.meaning().description()
                                + "\" collapses its meaning and purpose into one concept"
                                + " (IKE-Network/ike-issues#892)");
            }
        }
    }

    @Test
    @DisplayName("Every meaning and purpose concept any ledger-declared pattern's latest version"
            + " names carries an active definition whose normalized text differs from its FQN and"
            + " regular name — label echoes cannot return (IKE-Network/ike-issues#892)")
    void everyMeaningAndPurposeCarriesARealDefinition() {
        // Unconditional, no registry: DefinitionCompletionSet authored the 25 missing
        // definitions and revised the 9 label echoes; this gate keeps the inventory at
        // zero for both defect classes.
        Set<Long> meaningAndPurposeNids = new HashSet<>();
        for (KnowledgeSet.Declaration declaration : Ike.SET.declarations()) {
            if (declaration.kind() != KnowledgeSet.Declaration.Kind.PATTERN) {
                continue;
            }
            Latest<PatternEntityVersion> latest = calculator.latest(PrimitiveData.nid(declaration.publicId()));
            if (!latest.isPresent()) {
                continue;
            }
            PatternEntityVersion version = latest.get();
            meaningAndPurposeNids.add(version.semanticMeaningNid());
            meaningAndPurposeNids.add(version.semanticPurposeNid());
            for (FieldDefinitionForEntity field : version.fieldDefinitions()) {
                meaningAndPurposeNids.add(field.meaningNid());
                meaningAndPurposeNids.add(field.purposeNid());
            }
        }
        for (long nid : meaningAndPurposeNids) {
            String label = languageCalculator.getFullyQualifiedNameText(nid)
                    .map(FoundationFidelityIT::normalized).orElse("");
            String regularName = languageCalculator.getRegularDescriptionText(nid)
                    .map(FoundationFidelityIT::normalized).orElse("");
            boolean hasRealDefinition = false;
            for (SemanticEntityVersion definitionVersion : languageCalculator
                    .getDescriptionsForComponentOfType(nid, KernelConcept.DEFINITION_DESCRIPTION_TYPE.nid())) {
                String definition = languageCalculator.getTextFromSemanticVersion(definitionVersion)
                        .map(FoundationFidelityIT::normalized).orElse("");
                if (!definition.isEmpty() && !definition.equals(label) && !definition.equals(regularName)) {
                    hasRealDefinition = true;
                }
            }
            assertTrue(hasRealDefinition,
                    "meaning/purpose concept \"" + languageCalculator.getFullyQualifiedNameText(nid).orElse("nid " + nid)
                            + "\" carries no active definition description whose text says more than its"
                            + " own label — every meaning and purpose must carry a real definition"
                            + " (IKE-Network/ike-issues#892)");
        }
    }
}
