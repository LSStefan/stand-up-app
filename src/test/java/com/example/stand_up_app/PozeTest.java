package com.example.stand_up_app;

import com.example.stand_up_app.repository.ShowRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(BazaDeTestConfig.class)
class PozeTest {

    private static final String POZA = "https://example.com/afis.jpg";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ShowRepository showRepo;

    @AfterEach
    void stergePoza() {
        showRepo.updateImagine(1, null);
    }

    @Test
    void faraPozaSeAfiseazaImagineaImplicita() throws Exception {
        mvc.perform(get("/images/spectacol.svg")).andExpect(status().isOk());
        mvc.perform(get("/images/artist.svg")).andExpect(status().isOk());
        mvc.perform(get("/home"))
                .andExpect(content().string(containsString("src=\"/images/spectacol.svg\"")))
                .andExpect(content().string(containsString("src=\"/images/artist.svg\"")));
    }

    @Test
    void doarAdminulSchimbaPozaSpectacolului() throws Exception {
        mvc.perform(post("/admin/spectacole/1/poza").param("urlPoza", POZA).with(csrf()).with(user("ana").roles("CLIENT")))
                .andExpect(status().isForbidden());
        assertNull(showRepo.findById(1).orElseThrow().getImagineUrl());

        mvc.perform(post("/admin/spectacole/1/poza").param("urlPoza", POZA).with(csrf()).with(user("sefu").roles("ADMIN")))
                .andExpect(redirectedUrl("/admin/spectacole"));
        assertEquals(POZA, showRepo.findById(1).orElseThrow().getImagineUrl());
        mvc.perform(get("/home")).andExpect(content().string(containsString("src=\"" + POZA + "\"")));
    }
}
