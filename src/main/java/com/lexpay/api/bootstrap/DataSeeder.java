package com.lexpay.api.bootstrap;

import com.lexpay.api.domain.ClientType;
import com.lexpay.api.domain.LawFirm;
import com.lexpay.api.domain.SubTask;
import com.lexpay.api.domain.TaskScale;
import com.lexpay.api.domain.User;
import com.lexpay.api.domain.enums.EntityStatus;
import com.lexpay.api.domain.enums.UserRole;
import com.lexpay.api.domain.enums.UserStatus;
import com.lexpay.api.repository.ClientTypeRepository;
import com.lexpay.api.repository.LawFirmRepository;
import com.lexpay.api.repository.SubTaskRepository;
import com.lexpay.api.repository.TaskScaleRepository;
import com.lexpay.api.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final TaskScaleRepository taskScaleRepository;
    private final SubTaskRepository subTaskRepository;
    private final ClientTypeRepository clientTypeRepository;
    private final LawFirmRepository lawFirmRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(TaskScaleRepository taskScaleRepository,
                      SubTaskRepository subTaskRepository,
                      ClientTypeRepository clientTypeRepository,
                      LawFirmRepository lawFirmRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.taskScaleRepository = taskScaleRepository;
        this.subTaskRepository = subTaskRepository;
        this.clientTypeRepository = clientTypeRepository;
        this.lawFirmRepository = lawFirmRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedTaskScales();
        seedClientTypes();
        LawFirm firm = seedDefaultLawFirm();
        seedUsers(firm);
    }

    private void seedTaskScales() {
        seedScale("institution_of_proceedings", "Institution of proceedings", 1, new String[][]{
                {"1.01", "For letter of demand"},
                {"1.02", "Preparing, issuing, filing and service of Writs of Summons, endorsed with a Statement of Claim"},
                {"1.03", "Preparing, issuing, filing and service of Originating Notice"},
                {"1.04", "Preparing, issuing, presenting and service of any petition including any process touching the Constitution of the Republic of Zambia, complaint, appeal or application before the Industrial Relation Court, Tribunal, Commission, arbitrator, etc."},
                {"1.05", "Preparing, issuing, filing and service of any application for Habeas Corpus, or for any administrative orders, including an application for judicial review"},
                {"1.06", "Preparing, issuing, filing and service of a Concurrent Writ of Summons or Originating Summons"},
                {"1.07", "Renewing Writ of Summons or Originating Summons"}
        });

        seedScale("instructions", "Instructions", 2, new String[][]{
                {"2.01", "Attending on client, either formal or informal"},
                {"2.02", "Taking instructions for a statement of claim, petition, complaint, application, appeal or other process or proceedings"},
                {"2.03", "Taking instructions for a defence and counterclaim (if any) or for any answer or opposition to any process or proceeding mentioned in scales I"},
                {"2.04", "Attending on and interviewing any witness or possible witness for the trial and taking and preparing proofs of evidence"},
                {"2.05", "Requesting for and examining reports or opinions of expert"},
                {"2.06", "Examination of any place or property material to the proceedings"},
                {"2.07", "Searching and obtaining any relevant documents from any public office such as the Lands and Deeds Registry, Court Registry or any other public office"},
                {"2.08", "Attending on the other party or parties, or their advocates or their agents including attendances for negotiations for meditation or any settlement out of court"},
                {"2.09", "Collating documents for an affidavit or list of documents and for the Bundles of Documents or pleadings"},
                {"2.10", "Attending to inspect documents or produce documents for Inspection"},
                {"2.11", "Attending to any calculations to arrive at any damages or interest payable"},
                {"2.12", "Instructions for any Affidavit and preparation thereof"},
                {"2.13", "Preparing notes for trial or any hearing in Chambers or Court"},
                {"2.14", "Instructions for brief to State Counsel to advise on evidence or affidavit to use as evidence at the trial (where Counsel's opinion is justifiably sought)"}
        });

        seedScale("interlocutory_proceedings", "Interlocutory proceedings in Chambers", 3, new String[][]{
                {"3.01", "Preparation, issuing, filing and service of any summons application, notice of motion or appeal to a judge in Chambers"},
                {"3.02", "Preparing, issuing, filing and arranging Execution of -Writ of Elegit -Writ of Fieri Facias or any other Writ of execution or for possession of land"},
                {"3.03", "Preparing any other document (to include where necessary filing, service and delivery of any notice or document not otherwise provided for) including any document or application to"},
                {"3.03.1", "Amend any document"},
                {"3.03.2", "Obtaining any order for substituted service or for giving leave to serve out of the jurisdiction"},
                {"3.04", "Preparing, serving and delivery of:"},
                {"3.04.1", "Defence and counter claim if any"},
                {"3.04.2", "Answer, reply or opposition to a petition or any application in terms of scales 1.04 and 1.05 hereof"},
                {"3.04.3", "Request for particulars of any pleadings"},
                {"3.04.4", "Request for Interrogatories"},
                {"3.04.5", "Affidavit and list of documents"},
                {"3.04.6", "Notice to produce or admit documents"},
                {"3.05", "Preparing, filing and service of any order made in Chambers and any order or judgement or passed in Court"}
        });

        seedScale("attendance", "Attendance", 4, new String[][]{
                {"4.01", "Attendance in Chambers or Court on the hearing of any application, Interlocutory appeal or other nature"},
                {"4.02", "Attending State Counsel in conference"},
                {"4.03", "Waiting to attend to any application in Chambers or at Court, tribunal, Meditation, arbitration, Inquiry, commission etc."},
                {"4.04", "Waiting to attend before the Deputy or District Registrar in Chambers"},
                {"4.05", "Attending, conducting case in Court, before a Commission, referee or on mediation or arbitration or before any tribunal or inquiry"},
                {"4.06", "Attending to hear or collect reserved judgment or order or any decision"},
                {"4.07", "Attendance on client or any other party or authority on the telephone"},
                {"4.08", "Attending generally including attending upon client to report on progress or discuss matter, swear Affidavits, waiting for client, or witness, or attending upon any other authority pursuant to client's instructions"},
                {"4.09", "Attending to the matter generally including preparing letters, progress reports, and other reports, and researching into the law"},
                {"4.10", "Attendance upon receipt of letter, telegram, telefax, Email"},
                {"4.11", "Attending to tax costs, including attending to obtain appointment to tax and file bill of costs"}
        });

        seedScale("perusals", "Perusals", 5, new String[][]{
                {"5.01", "Of any statement of claim defence and counterclaim (if any), petition, complaint, application, appeal, answer, reply or any document being for any of the matter in scales to 1.02 to 1.05 here of, inclusive"},
                {"5.02", "Of any document, letter Including perusals of Counsel's opinion's or documents or inspection or any interlocutory process"}
        });

        seedScale("drawing_documents", "Drawing Documents", 6, new String[][]{
                {"6.01", "Drawing any in the proceedings or any brief or opinion not provided for herein"},
                {"6.02", "Drawing Bill of Costs and copies for taxation"},
                {"6.03", "For drawing case for Opinion of State Counsel, to advise on evidence or to settle any pleadings and affidavit for use as evidence (where Counsel's opinion is justifiably sought)"}
        });

        seedScale("opinions", "Opinions", 7, new String[][]{
                {"7.01", "For any written opinion given in anticipation of litigation"},
                {"7.02", "For any oral opinion given in anticipation of litigation"}
        });

        seedScale("communications", "Communications, Printing, photocopying, Messengers etc", 8, new String[][]{
                {"8.01", "For any letter, Email, telegram, telex or telefax for each page (Maximum)"},
                {"8.02", "Telephone per unit of three minutes or part thereof (Maximum)"},
                {"8.03", "Photographic, printed or carbon copy of any document being Exhibits to an Affidavit for Bundles of Pleadings and Documents (per page) (Maximum)"},
                {"8.04", "General fee for letters, petties, messengers, incidentals etc at 15% of the total bill (excluding disbursements) (minimum)"}
        });

        seedScale("subpoenas", "Subpoenas or Summons to Witness", 9, new String[][]{
                {"9.01", "For preparing, Issuing, filing and Service of subpoena or summons to witness and the Praecipefor each individual served"}
        });

        seedScale("travelling", "Travelling and out of Station Allowances", 10, new String[][]{
                {"10.01", "For travelling to inspect in Chambers or Courts, before a commission, a referee or an arbitrator on Mediation or before any Tribunal, inquiry or Commission beyond the Advocate's Station"},
                {"10.02", "Travelling within the Advocate's locality, town or station to attend Court, Tribunal, Inquiry, Commission mediation, arbitration other authority or any matter related to the conduct of a matter on behalf of a client."},
                {"10.03", "Note: If travel is by personal motor vehicle the Practitioner shall, in addition, be entitled to reasonable amounts expended on fuels"}
        });

        seedScale("appeals", "Appeals to the High Court", 11, new String[][]{
                {"11.01", "Preparing Notice of Appeal"},
                {"11.02", "Preparing Notices, Grounds of Appeal and any other document"},
                {"11.03", "Preparing Summons, Notice of Motion or Notice of Application relating to any appeal, Affidavit"},
                {"11.04", "Preparing record of Appeal, Case Record or Record of Proceedings, Collating Documents, Proofreading judge's Notes, Tribunal, Commission, or Magistrate's Note or any other Notes relevant to the Appeal"},
                {"11.05", "Preparing Heads of Arguments, List of Authorities including Notes for use at the hearing of the appeal"},
                {"11.06", "The above fees are in addition to appropriate fees prescribed under scales 1 to 10 above."}
        });
    }

    private void seedScale(String code, String name, int order, String[][] subTasks) {
        if (taskScaleRepository.findByCode(code).isPresent()) {
            return;
        }
        TaskScale scale = new TaskScale();
        scale.setCode(code);
        scale.setName(name);
        scale.setSortOrder(order);
        taskScaleRepository.save(scale);

        int subTaskOrder = 1;
        for (String[] subTaskData : subTasks) {
            SubTask subTask = new SubTask();
            subTask.setTaskScale(scale);
            subTask.setCode(subTaskData[0]);
            subTask.setDescription(subTaskData[1]);
            subTask.setSortOrder(subTaskOrder++);
            subTaskRepository.save(subTask);
        }
        log.info("Seeded task scale '{}' with {} sub-tasks", name, subTasks.length);
    }

    private void seedClientTypes() {
        createClientType("Individual", "Natural person client");
        createClientType("Corporate", "Company or registered business entity");
        createClientType("Government", "Government ministry, agency or parastatal");
        createClientType("NGO", "Non-governmental or non-profit organisation");
    }

    private void createClientType(String name, String description) {
        if (clientTypeRepository.existsByNameIgnoreCase(name)) {
            return;
        }
        ClientType type = new ClientType();
        type.setName(name);
        type.setDescription(description);
        clientTypeRepository.save(type);
    }

    private LawFirm seedDefaultLawFirm() {
        return lawFirmRepository.findByEmailIgnoreCase("info@lexpay.com").orElseGet(() -> {
            LawFirm firm = new LawFirm();
            firm.setName("LexPay Chambers");
            firm.setEmail("info@lexpay.com");
            firm.setPhone("+260970000000");
            firm.setAddress("123 Main Street");
            firm.setCity("Lusaka");
            firm.setZip("10101");
            firm.setStatus(EntityStatus.ACTIVE);
            return lawFirmRepository.save(firm);
        });
    }

    private void seedUsers(LawFirm firm) {
        createUser("Admin", "LexPay", "admin@lexpay.com", "Admin@123",
                UserRole.ADMIN, firm, true);
        createUser("Wayne", "Cypher", "wayne@lexpay.com", "secret",
                UserRole.ADMIN, firm, false);
    }

    private void createUser(String firstName, String lastName, String email, String rawPassword,
                            UserRole role, LawFirm firm, boolean superAdmin) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setGender("male");
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        user.setSuperAdmin(superAdmin);
        user.setLawFirm(firm);
        user.setEmailVerifiedAt(Instant.now());
        user.setAddress("123 Main Street");
        user.setNumber("+260970000000");
        user.setCity("Lusaka");
        user.setZip("10101");
        userRepository.save(user);
        log.info("Seeded user {} (superAdmin={})", email, superAdmin);
    }
}
