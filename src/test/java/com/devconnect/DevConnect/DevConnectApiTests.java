package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** End-to-end API checks for the Developer and Project modules (H2 in-memory DB). */
@SpringBootTest
class DevConnectApiTests {

    @Autowired WebApplicationContext context;
    @Autowired SkillRepository skillRepository;

    MockMvc mvc;
    static Long javaId, reactId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        if (javaId == null) {
            javaId = skillRepository.save(new Skill("Java", "Backend")).getId();
            reactId = skillRepository.save(new Skill("React", "Frontend")).getId();
        }
    }

    private String dev(String email, String phone, String extra) {
        return "{\"name\":\"Asha Rao\",\"email\":\"" + email + "\",\"phoneNumber\":\"" + phone
                + "\",\"bio\":\"Backend dev\",\"yearsOfExperience\":3.0" + extra + "}";
    }

    private long idOf(MvcResult r) throws Exception {
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(r.getResponse().getContentAsString());
        m.find();
        return Long.parseLong(m.group(1));
    }

    private long createDev(String email, String phone, String extra) throws Exception {
        return idOf(mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON)
                .content(dev(email, phone, extra))).andExpect(status().isCreated()).andReturn());
    }

    @Test
    void developerLifecycle() throws Exception {
        long id = createDev("asha@x.com", "+919876543210",
                ",\"githubUrl\":\"https://github.com/asha\",\"skillIds\":[" + javaId + "]");

        mvc.perform(get("/api/v1/developers/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@x.com"))
                .andExpect(jsonPath("$.skills[0]").value("Java"))
                .andExpect(jsonPath("$.phoneNumber").doesNotExist());

        mvc.perform(get("/api/v1/developers")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        // duplicate email -> 409
        mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON)
                .content(dev("asha@x.com", "+919800000001", ""))).andExpect(status().isConflict());

        // unknown id -> 404
        mvc.perform(get("/api/v1/developers/99999")).andExpect(status().isNotFound());

        // PATCH only bio; untouched fields stay, explicit null is ignored
        mvc.perform(patch("/api/v1/developers/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\":\"New bio\",\"name\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("New bio"))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.githubUrl").value("https://github.com/asha"))
                .andExpect(jsonPath("$.skills[0]").value("Java"));

        // PUT replaces everything: optional githubUrl & skills are cleared
        mvc.perform(put("/api/v1/developers/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(dev("asha2@x.com", "+919876543210", ",\"skillIds\":[" + reactId + "]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha2@x.com"))
                .andExpect(jsonPath("$.githubUrl").doesNotExist())
                .andExpect(jsonPath("$.skills", contains("React")));

        // PUT/PATCH conflict with another developer's email
        long other = createDev("other@x.com", "+919876500000", "");
        mvc.perform(patch("/api/v1/developers/" + other).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"asha2@x.com\"}")).andExpect(status().isConflict());
        mvc.perform(put("/api/v1/developers/99999").contentType(MediaType.APPLICATION_JSON)
                .content(dev("z@x.com", "+919811111111", ""))).andExpect(status().isNotFound());

        // skill search: match (case-insensitive, no duplicates) and non-match
        mvc.perform(get("/api/v1/developers/search").param("skill", "react"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value((int) id));
        mvc.perform(get("/api/v1/developers/search").param("skill", "Cobol"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void projectLifecycle() throws Exception {
        long owner = createDev("owner@x.com", "+919000000001", "");
        long member = createDev("nomember@x.com", "+919000000002", "");

        String body = "{\"projectTitle\":\"DevConnect\",\"description\":\"API\",\"ownerId\":" + owner
                + ",\"techStackIds\":[" + javaId + "," + reactId + "]}";
        long pid = idOf(mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                        .content(body)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.owner.id").value((int) owner))
                .andExpect(jsonPath("$.techStack", contains("Java", "React")))
                .andExpect(jsonPath("$.memberCount").value(1)).andReturn());

        mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                .content(body.replace("\"ownerId\":" + owner, "\"ownerId\":99999")))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/projects/" + pid)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/projects/99999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/projects")).andExpect(status().isOk());

        // PATCH description only
        mvc.perform(patch("/api/v1/projects/" + pid).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Updated\",\"githubUrl\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated"))
                .andExpect(jsonPath("$.projectTitle").value("DevConnect"))
                .andExpect(jsonPath("$.techStack", hasSize(2)));

        // PUT replaces; tech stack becomes just Java
        mvc.perform(put("/api/v1/projects/" + pid).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectTitle\":\"DevConnect v2\",\"description\":\"New\",\"techStackIds\":["
                                + javaId + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("DevConnect v2"))
                .andExpect(jsonPath("$.techStack", contains("Java")))
                .andExpect(jsonPath("$.owner.id").value((int) owner));
        mvc.perform(put("/api/v1/projects/99999").contentType(MediaType.APPLICATION_JSON)
                .content("{\"projectTitle\":\"x\",\"description\":\"y\"}")).andExpect(status().isNotFound());

        // skill search & projects by developer
        mvc.perform(get("/api/v1/projects/search").param("skill", "JAVA"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id==" + pid + ")]", hasSize(1)));
        mvc.perform(get("/api/v1/projects/search").param("skill", "React"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id==" + pid + ")]", hasSize(0)));
        mvc.perform(get("/api/v1/projects/developers/" + owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/v1/projects/developers/" + member))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/v1/projects/developers/99999")).andExpect(status().isNotFound());
    }
}
