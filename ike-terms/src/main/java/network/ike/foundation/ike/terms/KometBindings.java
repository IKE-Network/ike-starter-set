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
import dev.ikm.tinkar.entity.builder.KnowledgeSet;

import java.util.UUID;

/**
 * Komet's terms: the components Komet and its plugins name in their own code beyond the
 * kernel, bound in {@link Ike#KOMET} ({@code dev.ikm.komet.terms.KometConcept}) under the names
 * Komet already gave them, with misspellings fixed ({@code PATH_OPTIONS_FOR_EDIT_COORDINATE},
 * {@code PROMOTION_PATH_FOR_EDIT_COORDINATE}). Several are bound in the set's own classes too,
 * under the set's names ({@code IMAGE_FIELD} is {@code IMAGE_DISPLAY_FIELD} there): a component
 * may have a binding in each context that names it. Generated from the set and committed into
 * Komet's {@code komet-terms} module; {@code CommittedBindingsDriftTest} holds the committed
 * class to this list.
 * <p>
 * The members are the {@code KometTerm} constants Komet had (2026-10-05), generated as {@code KometConcept} since 2026-10-14, less
 * {@code CURRENT_ACTIVITY}, which nothing named, and the constants that main code in Komet
 * and its plugins used beyond the kernel, each one a component of the set.
 * Komet's window, pane and preference settings are not here: they name JavaFX properties,
 * nothing reaches a store, and they stay in Komet's hand-written {@code KometSettingTerm}.
 */
final class KometBindings {

    private KometBindings() {
    }

    static void compose(KnowledgeSet set) {
        bind(set, "12b9e103-060e-3256-9982-18c1191af60e", "ACCEPTABLE");
        bind(set, "23f69f6f-a502-5876-a835-2b1b4d5ce91e", "ALLOWED_STATES_FOR_STAMP_COORDINATE");
        bind(set, "927da7ac-3403-5ccc-b07b-88f60cc3a5f8", "ANY_COMPONENT");
        bind(set, "337e93ba-531b-59a4-8153-57dca00e58d2", "AUTHOR_FOR_EDIT_COORDINATE");
        bind(set, "9c6fbddd-58bd-5881-b926-c813bbff849b", "AXIOM_FOCUS");
        bind(set, "cd23d88d-2fcd-4007-8829-97e37bf336aa", "BLANK_CONCEPT");
        bind(set, "4b90e89d-2a0e-5ca3-8ae5-7498d148a9d2", "CLASSIFIER_FOR_LOGIC_COORDINATE");
        bind(set, "16486419-5d1c-574f-bde6-21910ad66f44", "CONCEPT_ASSEMBLAGE_FOR_LOGIC_COORDINATE");
        bind(set, "081273cd-92dd-593c-9d9b-63d33838e70b", "CONCEPT_CONSTRAINTS");
        bind(set, "dca9854d-9e4c-5e8a-8b30-6c1af6901bb8", "CONCEPT_FOCUS");
        bind(set, "e83d322c-e275-5392-a5db-1de5fe98acb5", "DEFAULT_MODULE_FOR_EDIT_COORDINATE");
        bind(set, "6edf734d-7f57-5430-9164-6ee0824fd94b", "DESCRIPTION_FOCUS");
        bind(set, "aef80e34-b2dd-5dca-a989-3e0ee2699be3", "DESCRIPTION_LOGIC_PROFILE_FOR_LOGIC_COORDINATE");
        bind(set, "44c7eab6-fdb8-5427-9d7a-52ab63f7a6f9", "DESCRIPTION_TYPE_PREFERENCE_LIST_FOR_LANGUAGE_COORDINATE");
        bind(set, "349cfd1d-10fd-5f8d-a0a5-d5ef0932b4da", "DESTINATION_MODULE_FOR_EDIT_COORDINATE");
        bind(set, "529a7069-bd33-59e6-b2ce-537fa874360a", "DEVELOPMENT_MODULE");
        bind(set, "c060ffbf-e95f-5960-b296-8a3255c820ac", "DIALECT_ASSEMBLAGE_PREFERENCE_LIST_FOR_LANGUAGE_COORDINATE");
        bind(set, "1cdacc80-0dea-580f-a77b-8a6b273eb673", "DIGRAPH_FOR_LOGIC_COORDINATE");
        bind(set, "4e627b9c-cecb-5563-82fc-cb0ee25113b1", "DISPLAY_FIELDS");
        bind(set, "85ff6e8f-9151-5428-a5f0-e07844b69260", "DOUBLE_FIELD");
        bind(set, "61da7e50-f606-5ba0-a0df-83fd524951e7", "DYNAMIC_COLUMN_DATA_TYPES");
        bind(set, "0d94ceeb-e24f-5f1a-84b2-1ac35f671db5", "DYNAMIC_REFERENCED_COMPONENT_RESTRICTION");
        bind(set, "fb591801-7b37-525d-980d-98a1c63ceee0", "FLOAT");
        bind(set, "eb9a5e42-3cba-356d-b623-3ed472e20b30", "GB_ENGLISH_DIALECT");
        bind(set, "65af466b-360c-58b2-8b7d-2854150029a8", "GREATER_THAN");
        bind(set, "c1baba19-e918-5d2c-8fa4-b0ad93e03186", "GREATER_THAN_OR_EQUAL_TO");
        bind(set, "cd9ea037-0af9-586b-9369-7bc044cdb8f7", "IMAGE_FIELD");
        bind(set, "9ecf4d76-4346-5e5d-8316-bdff48a5c154", "INFERRED_ASSEMBLAGE_FOR_LOGIC_COORDINATE");
        bind(set, "a2d37d2d-ac49-589f-ba36-ac9b8808b00b", "INTRINSIC_ROLE");
        bind(set, "46bccdc4-8fb6-11db-b606-0800200c9a66", "IS_A");
        bind(set, "34a6dae3-e5e9-50db-a9ee-69c1067911d8", "KOMET_MODULE");
        bind(set, "42dff20f-5ed2-559a-91ad-91d44a573c63", "LANGUAGE_COORDINATE_NAME");
        bind(set, "b0ad4d77-e1bc-5fd1-922e-5fad675e9bfd", "LANGUAGE_SPECIFICATION_FOR_LANGUAGE_COORDINATE");
        bind(set, "6f96e8cf-5568-5e49-8a90-aa6c65125ee9", "LESS_THAN");
        bind(set, "6dfacbd5-8344-5794-9fda-bec95b2aa6c9", "LESS_THAN_OR_EQUAL_TO");
        bind(set, "7dccd042-b0b8-5cec-a1bc-6de676b92f4b", "LOGICAL_DEFINITION");
        bind(set, "c16eb414-8840-54f8-9bd2-e2f1ab37e19d", "LOGICAL_EXPRESSION_FIELD");
        bind(set, "a06158ff-e08a-5d7d-bcfa-6cbfdb138910", "MEANING");
        bind(set, "4fa29287-a80e-5f83-abab-4b587973e7b7", "MEMBERSHIP_SEMANTIC");
        bind(set, "40d1c869-b509-32f8-b735-836eac577a67", "MODULE");
        bind(set, "bf69c4f1-95c9-5956-a10a-d3ba9276c019", "MODULES_FOR_STAMP_COORDINATE");
        bind(set, "3fe047f0-33b0-5254-91c2-43e65f90d30b", "MODULE_EXCLUSION_SET_FOR_STAMP_COORDINATE");
        bind(set, "67cd64f1-96d7-5110-b847-556c055ac063", "MODULE_FOR_VERSION");
        bind(set, "19305aff-95d9-55d9-b015-825cc68eadc7", "MODULE_OPTIONS_FOR_EDIT_COORDINATE");
        bind(set, "f36e7ca6-34a2-58b5-8b25-736457515f9c", "MODULE_PREFERENCE_LIST_FOR_LANGUAGE_COORDINATE");
        bind(set, "ddeda759-e89c-5186-aa40-d63070756ab4", "MODULE_PREFERENCE_ORDER_FOR_STAMP_COORDINATE");
        bind(set, "fc965c5d-ad17-555e-bcb5-b78fd45c8c5f", "NAVIGATION_CONCEPT_SET");
        bind(set, "d4cc29ae-c0c1-563a-985d-5165a768dd44", "NOT_APPLICABLE");
        bind(set, "b4c3f6f9-6937-30fd-8412-d0c77f8a7f73", "PART_OF");
        bind(set, "4459d8cf-5a6f-3952-9458-6d64324b27b7", "PATH");
        bind(set, "748e073c-fea7-58dd-8aa3-f18fdd82ddfc", "PATH_FOR_PATH_COORDINATE");
        bind(set, "ad3dd2dd-ddb0-584c-bea4-c6d9b91d461f", "PATH_FOR_VERSION");
        bind(set, "2110c10c-9174-55aa-8ffe-91650c77d0b3", "PATH_OPTIONS_FOR_EDIT_COORDINATE");
        bind(set, "f33e1668-34dd-53dd-8728-31b29934b482", "PATH_ORIGINS_FOR_STAMP_PATH");
        bind(set, "31173582-a49d-51c6-813f-f42d0976aaea", "POSITION_ON_PATH");
        bind(set, "db124d3b-c1bb-530e-8fd4-577f570355be", "PROMOTION_PATH_FOR_EDIT_COORDINATE");
        bind(set, "e0de0d09-6e27-5738-bc8f-0fc94bb115fc", "PROPERTY_PATTERN_IMPLICATION");
        bind(set, "c3dffc48-6493-54df-a2f0-14be8ba03091", "PURPOSE");
        bind(set, "862cc189-bbcb-51a0-89a4-16e1854be247", "ROOT_FOR_LOGIC_COORDINATE");
        bind(set, "cfd2a47e-8169-5e71-9122-d5b73efd990a", "STATED_ASSEMBLAGE_FOR_LOGIC_COORDINATE");
        bind(set, "614017af-9903-53d9-aab4-15fd02193dce", "STATED_NAVIGATION");
        bind(set, "0608e233-d79d-5076-985b-9b1ea4e14b4c", "STATUS_FOR_VERSION");
        bind(set, "10b873e2-8247-5ab5-9dec-4edef37fc219", "STATUS_VALUE");
        bind(set, "845274b5-9644-3799-94c6-e0ea37e7d1a4", "UNIVERSALLY_UNIQUE_IDENTIFIER");
        bind(set, "4be7118f-e6ab-5dc7-bcba-b2cc8b028492", "UNMODELED_ROLE_CONCEPT");
        bind(set, "bca0a686-3516-3daf-8fcf-fe396d13cfad", "US_ENGLISH_DIALECT");
        bind(set, "dea8cb0f-9bb5-56bb-af27-a14943cb24ba", "UUID_FIELD");
        bind(set, "3e56c6b6-5371-11eb-ae93-0242ac130002", "VERTEX_FIELD");
        bind(set, "e973f077-a99d-59e6-b7bd-804e87e0e639", "VERTEX_SORT");
        bind(set, "347cd3f2-8130-5032-8960-091e194e9afe", "VERTEX_STATE_SET");

        // Komet's actions (ActionModelSet): the parent the action consistency check walks, the
        // actions Komet implements, the outcomes a result reports, and the patterns runs take.
        bind(set, "bc394f75-e8c9-5f9e-aa30-d9db1523fb32", "KOMET_ACTION");
        bind(set, "d79be663-33f0-5208-923f-2245e67b6cca", "ACTIVATE_COMPONENT");
        bind(set, "e258555e-fe67-5bfc-8340-7707177e1dbc", "INACTIVATE_COMPONENT");
        bind(set, "18d930ea-9ced-5cc2-b19f-257547037d03", "EDIT_DOCUMENT_BLOCK");
        bind(set, "bb7aec19-81a6-5e4d-87cb-425ee4b77001", "ADD_ANF_STATEMENT");
        bind(set, "2fae24f5-0776-5aaa-a4d8-8ce288c1a075", "EDIT_ANF_STATEMENT");
        bind(set, "11602b2b-1b19-5fdb-b67b-e7d0e9977a54", "PROMOTE_TO_COMPLEX_CONCEPT");
        bind(set, "cd4f4488-ca4c-5e44-904e-ca91b5399c6d", "EDIT_DOCUMENT_SENTENCE");
        bind(set, "35f59e27-9fef-52a9-b9cf-0baa0848e27f", "ADD_DOCUMENT_BLOCK");
        bind(set, "265acd37-710f-5cbb-9e33-a1a7650e5622", "DELETE_DOCUMENT_BLOCK");
        // The navigate actions: the category a request from outside Komet is limited to
        // (dev-komet-links), and the first action in it.
        bind(set, "3fccca1d-3321-5c74-b663-405c5efc7063", "NAVIGATE_ACTION");
        bind(set, "d0bcbede-c903-58ac-a4cc-e9bba50844d1", "OPEN_COMPONENT");
        bind(set, "3fe482aa-1959-519c-9c5f-590122e889d0", "OPEN_DOCUMENT");
        // The read action that makes a Komet link (dev-komet-links); a link cannot ask for it.
        bind(set, "f98967ea-cfa9-5270-8acb-07d9272e83a4", "COPY_LINK");
        // Writing a concept set specification (#1445), and the input both actions take.
        bind(set, "0493e9f1-276d-5594-8cd7-3f80e0897403", "ADD_CONCEPT_SET_SPECIFICATION");
        bind(set, "fdc8dad3-e9ed-5f90-be68-9e74d7157dc3", "EDIT_CONCEPT_SET_SPECIFICATION");
        // Making a concept set by its name, and giving it a further name (#1445), and their inputs.
        bind(set, "223a2a90-c1ce-54a7-b9b7-27910b2a0f14", "ADD_CONCEPT_SET");
        bind(set, "6f91df98-6587-52c6-8ff1-fc69be9fd9d5", "ADD_CONCEPT_SET_NAME");
        // The storage actions and the read action that writes a file (#1313), and their inputs.
        bind(set, "f7f815c1-a9e1-53bf-937d-cf5785b77ce2", "REMOVE_FROM_KNOWLEDGE_BASE");
        bind(set, "8dcd9eeb-3849-58ab-8cc8-568a77d43e4b", "SHARE_DOCUMENT");
        bind(set, "4f214783-60e7-555f-9c5f-dff676aa14ed", "MAKE_DOCUMENT_LOCAL");
        bind(set, "f9804fe7-3176-5a5e-ab25-3e58c02a16e9", "DELETE_DOCUMENT");
        bind(set, "3c90d8da-8eb0-55e7-ab35-f4c0d42a9b0a", "EXPORT_TO_FILE");
        bind(set, "f789e6f8-227e-5b6e-85de-3b747a64b8d7", "IMPORT_FROM_FILE");
        bind(set, "a0bdab4e-69db-559d-ac82-24e3f1af7702", "ACTION_COMPLETED");
        bind(set, "f72d46df-3a28-5d99-b89a-2fc45311803d", "ACTION_REFUSED");
        bind(set, "2b555975-4639-5c58-bea4-8288e281cffa", "ACTION_FAILED");
        bind(set, "e2b99626-2ba5-5e24-a5ac-03378d63de0c", "ACTION_DEFINITION_PATTERN");
        bind(set, "6fde6318-1f30-531c-8b0c-374baaf4a9e5", "COMPONENT_ACTION_INPUT_PATTERN");
        bind(set, "4f7e66dc-ecad-5e59-a684-480a07be21ed", "DOCUMENT_BLOCK_EDIT_INPUT_PATTERN");
        bind(set, "d500cc84-978b-543b-9011-0fefa0166507", "ANF_STATEMENT_TREE_INPUT_PATTERN");
        bind(set, "3891e739-23c3-51e3-b048-580330566298", "COMPLEX_CONCEPT_PROMOTION_INPUT_PATTERN");
        bind(set, "0cdf0685-7e3a-5b8e-9b17-e91867221cf3", "CONCEPT_SET_SPECIFICATION_TREE_INPUT_PATTERN");
        bind(set, "08f6cc61-4755-5863-9eaf-1f5cbe652a79", "CONCEPT_SET_INPUT_PATTERN");
        bind(set, "04271e37-6005-5780-bd40-24d04e612fde", "CONCEPT_SET_NAME_INPUT_PATTERN");
        bind(set, "0c165219-451c-5597-beb8-a2d404e67742", "DOCUMENT_BLOCK_INSERTION_INPUT_PATTERN");
        bind(set, "8e47c5e8-9adc-510c-a368-e6b7a3530152", "DATA_GROUP_INPUT_PATTERN");
        bind(set, "11b3bbab-e57e-527b-b5ae-7d22cb09dff2", "FILE_EXPORT_INPUT_PATTERN");
        bind(set, "364689a9-a019-54ba-9628-91517795ec7c", "FILE_IMPORT_INPUT_PATTERN");
        bind(set, "c0f13898-fa2a-5b10-aa22-cf0885144af0", "VERSION_CHANGE_RESULT_PATTERN");
        // The parts of a pattern and of a semantic that Komet's pattern editor names. It had six
        // concepts of its own for them; it uses the set's (IKE-Network/ike-issues#1468, row KC1).
        bind(set, "996d0023-a355-422f-a84d-16dda6ece1b0", "PATTERN_MEANING_FIELD");
        bind(set, "352c821b-7a11-454c-a127-48ad3206573d", "PATTERN_PURPOSE_FIELD");
        bind(set, "74dffbed-0bef-44a4-8ad6-8cff84fe47ae", "FIELD_DEFINITION_MEANING_FIELD");
        bind(set, "93239959-50e6-4645-b5fc-6d47da92e666", "FIELD_DEFINITION_PURPOSE_FIELD");
        bind(set, "02273b53-fce7-4cbe-921d-2cff67e81ad5", "FIELD_DEFINITION_DATA_TYPE_FIELD");
        bind(set, "f6572c76-b5c0-41da-99c0-4344694e7e3c", "SEMANTIC_FIELD_FIELD");
    }

    private static void bind(KnowledgeSet set, String uuid, String constant) {
        set.bind(PublicIds.of(UUID.fromString(uuid)), Ike.KOMET, constant);
    }
}
