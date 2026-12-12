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

import dev.ikm.tinkar.common.service.PrimitiveData;
import dev.ikm.tinkar.entity.builder.ActiveStamp;
import dev.ikm.tinkar.entity.builder.BindingClass;
import dev.ikm.tinkar.entity.builder.KnowledgeSet;
import dev.ikm.tinkar.entity.builder.Stamp;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.DefaultsTemplateTerm;
import dev.ikm.tinkar.terms.KernelConcept;

/**
 * Ledger-internal handles for the IkeFoundation knowledge set: the session root and the
 * reference handles the sections cite. Handles are conveniences over derived
 * identities — never identity sources. Consumers use the generated bindings class
 * (network.ike.foundation.ike.bindings.IkeConcept and IkePattern), not this one.
 */
public final class Ike {

    private Ike() {
    }

    /**
     * The knowledge set — its UUID is the permanent type-5 namespace from which
     * every identity in the set derives. Never change it.
     */
    public static final KnowledgeSet SET = KnowledgeSet.of("d890e06f-ec35-429a-b541-d0ead19695e2");

    /**
     * The binding class of the set's stamps: the generated {@code IkeStamp} enum, through which
     * code outside the ledger authors under the set's stamps without depending on it. Named
     * like the set's own bindings ({@code Ike}), so the stamps join them as their stamp enum.
     */
    public static final BindingClass STAMPS = SET.bindingClass("Ike");

    /**
     * The kernel: the components tinkar-core and its stores name in their own code, generated
     * into {@code dev.ikm.tinkar.terms.KernelConcept} and {@code KernelPattern} and committed
     * there (see {@link KernelBindings}).
     */
    public static final BindingClass KERNEL = SET.bindingClass("dev.ikm.tinkar.terms", "Kernel");

    /**
     * Komet's terms: the components Komet and its plugins name beyond the kernel, generated
     * into {@code dev.ikm.komet.terms.KometConcept} and committed there (see {@link KometBindings}).
     */
    public static final BindingClass KOMET = SET.bindingClass("dev.ikm.komet.terms", "Komet");

    /** The set's module concept — the export dimension for this knowledge. */
    public static final ConceptFacade MODULE =
            SET.conceptRef("IkeFoundation module (IkeFoundation)");

    /**
     * The AsciiDoc document module — the export dimension that carries or omits the
     * AsciiDoc document vocabulary as a unit (IKE-Network/ike-issues#468); declared by
     * {@link AsciiDocModelSet}.
     */
    public static final ConceptFacade ASCIIDOC_MODULE =
            SET.conceptRef(AsciiDocModelSet.MODULE_FQN);
    /** The set's root concept. */
    public static final ConceptFacade ROOT =
            SET.conceptRef("IkeFoundation root (IkeFoundation)");

    /**
     * Community authorship: the IKE Network itself, attributed as author for
     * content synthesized by tooling on the Network's behalf (starter-set
     * ingest, IKE-Network/ike-issues#872) rather than by an individual editor
     * or an ingested upstream source. Resolves the curator-identity TODO this
     * scaffold generates by default.
     */
    public static final ConceptFacade IKE_COMMUNITY =
            SET.conceptRef("IKE Community (IkeFoundation)");

    /**
     * The pre-release set's ONE declared inception stamp (IKE-Network/ike-issues#894):
     * every version this ledger writes outside the Defaults and templates module carries
     * it. The time is the platform's named inception instant,
     * {@link PrimitiveData#INCEPTION_EPOCH} — a sentinel that renders as the word
     * "Inception" on every surface, timezone-proof — per KEC's ruling (2026-07-18): the
     * set has not been released, so all of it is still at inception. Declaring the
     * stamps here, once, is what makes "one set of inception stamps" compiler-visible;
     * a further IKE stamp cannot appear without editing this class, and the fidelity
     * gate's stamp test would refuse it.
     *
     * <p>The path is the Primordial path, and the starter set is the only content there
     * (KEC's ruling, 2026-12-12). Position on a path is computed by path origins: every
     * other path originates, directly or through another path, from the Primordial path,
     * so a view on any path, at any time, reads the starter set. On the Development path,
     * where the stamps were until then, a view before Inception read none of it, and the
     * reasoner could not run at a moment before 2026. Content a source brings for a
     * component the starter set also declares is on a path nearer the view, so it is the
     * one read, whatever its time.
     */
    public static final ActiveStamp INCEPTION = Stamp.active(PrimitiveData.INCEPTION_EPOCH,
            IKE_COMMUNITY, MODULE, KernelConcept.PRIMORDIAL_PATH);

    /**
     * The inception stamp's Defaults-and-templates-module counterpart, at the same
     * declared time: the module dimension alone separates support content (the Data Type
     * Defaults tuple, the worked Preferred Reviewer default) from the foundation
     * terminology — see the live-and-die invariant on
     * {@link DefaultsTemplateTerm#DEFAULTS_AND_TEMPLATES_MODULE}.
     */
    public static final ActiveStamp DEFAULTS_INCEPTION = Stamp.active(PrimitiveData.INCEPTION_EPOCH,
            IKE_COMMUNITY, DefaultsTemplateTerm.DEFAULTS_AND_TEMPLATES_MODULE,
            KernelConcept.PRIMORDIAL_PATH);

    /**
     * The inception stamp's AsciiDoc-document-module counterpart, at the same declared
     * time: the module dimension alone separates the AsciiDoc document vocabulary
     * ({@link AsciiDocModelSet}) from the foundation terminology, so a store can carry or
     * omit it as a unit (IKE-Network/ike-issues#468).
     */
    public static final ActiveStamp ASCIIDOC_INCEPTION = Stamp.active(PrimitiveData.INCEPTION_EPOCH,
            IKE_COMMUNITY, ASCIIDOC_MODULE, KernelConcept.PRIMORDIAL_PATH);
}
