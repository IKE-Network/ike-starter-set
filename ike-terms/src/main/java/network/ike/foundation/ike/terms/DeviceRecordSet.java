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
import dev.ikm.tinkar.entity.builder.KnowledgeSet;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.EntityProxy;
import dev.ikm.tinkar.terms.KernelConcept;

/**
 * Declares the record of a device and the filing of a finding (IKE-Network/ike-issues#1468, rows
 * BP2 and BR3; ike-lab-documents topic {@code dev-benefit-risk-blocks}). KEC, 2026-12-12: "In this
 * batch", "Starter set, both" for the two that describe devices, and each draft accepted with his
 * changes.
 *
 * <p><b>The device record</b> is one tree in one semantic, about the device concept at its root,
 * as a decision tree is about its decision. Beneath the device are the materials it is made of or
 * the targets it detects, the family it belongs to, and the hazards it brings. What is stated of
 * its use is ANF statements, named by reference through the decision tree's {@code Statement}
 * key. KEC: "I think we always do an ANF statement", with the ANF narrative statement as the
 * fallback, so the record has no key for a sentence in words.
 *
 * <p><b>The filed finding</b> is not a tree. What someone observed is an ANF statement, and
 * entering it against a hazard and a material is the curator's act, with a STAMP of its own, so
 * each entry is a semantic with fields: "Per entry", and "Drop the field" for the finding in
 * words, which are those of the statement it is about. A count statement that a finding does not
 * name, and a gate word it does not have, are left empty by whoever writes the semantic.
 *
 * <p><b>The fully qualified names are frozen</b> once a published knowledge base carries them:
 * every concept and pattern takes the set's derived identity,
 * {@code T5(d890e06f…, "<name> (IkeFoundation)")}.
 */
final class DeviceRecordSet {

    private static final EntityProxy.Concept IKE_BASE_MODEL_CONCEPT =
            EntityProxy.Concept.make("IKE base model concept", PublicIds.of("bc59d656-83d3-47d8-9507-0e656ea95463"));

    private DeviceRecordSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        // ── The device record ────────────────────────────────────────────────
        set.concept(fqn("Device record model")).at(inception)
                .synonym("Device record model")
                .definition("The pattern for a device record, the kinds of its parts, and the keys of"
                        + " what is said of a part.")
                .isA(IKE_BASE_MODEL_CONCEPT);
        concept(set, inception, "Device record node", "Device record model",
                "A part of a device record: the device, a material, a target, a family or a hazard.");
        concept(set, inception, "Device node", "Device record node",
                "The root of a device record: the device the record is of.");
        concept(set, inception, "Device material node", "Device record node",
                "A material the device is made of.");
        concept(set, inception, "Device target node", "Device record node",
                "Something a diagnostic test detects.");
        concept(set, inception, "Device family node", "Device record node",
                "A family the device's materials or targets belong to, with its members.");
        concept(set, inception, "Device hazard node", "Device record node",
                "A hazard the device brings.");
        concept(set, inception, "Device record property", "Device record model",
                "A key of what is said of a part of a device record.");
        concept(set, inception, "Family members", "Device record property",
                "The members of a family, by reference.");

        concept(set, inception, "Device record", "Device record model",
                "What is recorded of one device, as one tree: its root is the device, and beneath it"
                        + " are the materials it is made of or the targets it detects, the family it"
                        + " belongs to, the hazards it brings, and what is stated of its use. A record"
                        + " with targets and no materials is the record of a test. The meaning of the"
                        + " device record pattern.");
        concept(set, inception, "Device record structure", "Device record model",
                "Carrying a device record as a tree: the purpose of the device record pattern and its"
                        + " field.");
        concept(set, inception, "Device record content", "Device record model",
                "The tree that is the device record: the field of the device record pattern.");
        ConceptFacade deviceRecordStructure = set.conceptRef(fqn("Device record structure"));
        set.pattern(fqn("Device record pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Device record")))
                .purpose(deviceRecordStructure)
                .field(set.conceptRef(fqn("Device record content")), deviceRecordStructure, KernelConcept.DITREE_FIELD)
                .synonym("Device record pattern")
                .definition("One device record, as one tree about the device concept at its root: its"
                        + " vertices are the device, its materials or targets, its family and its"
                        + " hazards. What the record states of the device's use is named through the"
                        + " decision tree's Statement key: ANF statements, by reference.");

        // ── The filed finding ────────────────────────────────────────────────
        set.concept(fqn("Filed finding model")).at(inception)
                .synonym("Filed finding model")
                .definition("The pattern for a filed finding, and the meanings of its fields.")
                .isA(IKE_BASE_MODEL_CONCEPT);
        concept(set, inception, "Filed finding", "Filed finding model",
                "An observation entered against a hazard and a material, or for a test against a target"
                        + " it detects. The observation is an ANF statement; entering it is a curator's"
                        + " act, with a stamp of its own. The meaning of the filed finding pattern.");
        concept(set, inception, "Finding filing", "Filed finding model",
                "Entering what was observed against a hazard and against a material or a target, so"
                        + " that it is found from any device that shares them: the purpose of the filed"
                        + " finding pattern and its fields.");
        concept(set, inception, "Filed hazard", "Filed finding model",
                "The hazard the finding is entered against.");
        concept(set, inception, "Filed against", "Filed finding model",
                "The material the finding is entered against, or the target for a diagnostic test;"
                        + " never both.");
        concept(set, inception, "Count statement", "Filed finding model",
                "The statement of how many the share was counted among, where the finding names one.");
        concept(set, inception, "Finding source", "Filed finding model",
                "The source of the finding, as cited.");
        concept(set, inception, "Gate result word", "Filed finding model",
                "The word for the finding's result that a gate reads, until the points of a scale are"
                        + " terms.");
        ConceptFacade filing = set.conceptRef(fqn("Finding filing"));
        set.pattern(fqn("Filed finding pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Filed finding")))
                .purpose(filing)
                .field(set.conceptRef(fqn("Filed hazard")), filing, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Filed against")), filing, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Count statement")), filing, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Finding source")), filing, KernelConcept.STRING)
                .field(set.conceptRef(fqn("Gate result word")), filing, KernelConcept.STRING)
                .synonym("Filed finding pattern")
                .definition("One finding entered against a hazard and against a material or a target."
                        + " Its referenced component is the ANF statement of what was observed. Its"
                        + " fields are the hazard, the material or the target, the statement of how many"
                        + " the share was counted among, the source as cited, and the word a gate reads."
                        + " Each entry of a findings block is a semantic of its own, so each filing has"
                        + " its own STAMP.");
    }

    static String fqn(String name) {
        return name + " (IkeFoundation)";
    }

    private static void concept(KnowledgeSet set, ActiveStamp stamp, String name, String parent, String definition) {
        named(set, stamp, name, name, parent, definition);
    }

    /** A concept whose regular name, the one shown, is shorter than its fully qualified name. */
    private static void named(KnowledgeSet set, ActiveStamp stamp, String name, String shownAs, String parent,
                              String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(shownAs)
                .definition(definition)
                .isA(set.conceptRef(fqn(parent)));
    }
}
