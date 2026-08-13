package com.hkjc.training.member

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * THE HTTP TEST PATTERN FOR THIS REPOSITORY. Test names are behaviour sentences, and every
 * failure path asserts the stable error `code` rather than the message text — clients branch
 * on the code, so that is what a test must protect.
 */
@SpringBootTest
@AutoConfigureMockMvc
class MemberControllerTest {
    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `an existing member returns 200 with tier and balance`() {
        mockMvc
            .perform(get("/api/v1/members/M-100"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.memberId").value("M-100"))
            .andExpect(jsonPath("$.tier").value("GOLD"))
            .andExpect(jsonPath("$.pointsBalance").isNumber)
    }

    @Test
    fun `an unknown member returns 404 with MEMBER_NOT_FOUND code`() {
        mockMvc
            .perform(get("/api/v1/members/M-404"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.code").value("MEMBER_NOT_FOUND"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.path").value("/api/v1/members/M-404"))
            .andExpect(jsonPath("$.timestamp").exists())
    }

    @Test
    fun `earning points returns 200 with the points awarded at the tier rate`() {
        mockMvc
            .perform(earnPoints(memberId = "M-200", amount = "100"))
            .andExpect(status().isOk)
            // SILVER earns 1.2x
            .andExpect(jsonPath("$.pointsEarned").value(120))
    }

    @Test
    fun `a zero amount is rejected by bean validation with 400`() {
        mockMvc
            .perform(earnPoints(memberId = "M-200", amount = "0"))
            .andExpect(status().isBadRequest)
    }

    private fun earnPoints(
        memberId: String,
        amount: String,
    ): MockHttpServletRequestBuilder =
        post("/api/v1/members/$memberId/points")
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {
                  "amount": $amount
                }
                """.trimIndent(),
            )
}
