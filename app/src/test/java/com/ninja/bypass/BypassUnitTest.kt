package com.ninja.bypass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 链接校验逻辑的单测：只有 https://auth.platorelay.com/a?d= 开头的链接才放行。
 */
class LinkValidatorTest {

    @Test
    fun `valid prefixed link passes`() {
        val link = "https://auth.platorelay.com/a?d=abc123"
        assertTrue(LinkValidator.isValid(link))
    }

    @Test
    fun `empty link fails`() {
        assertFalse(LinkValidator.isValid(""))
    }

    @Test
    fun `http without s fails`() {
        assertFalse(LinkValidator.isValid("http://auth.platorelay.com/a?d=abc"))
    }

    @Test
    fun `other host fails`() {
        assertFalse(LinkValidator.isValid("https://auth.platoreio.com/a?d=abc"))
    }

    @Test
    fun `missing d param fails`() {
        assertFalse(LinkValidator.isValid("https://auth.platorelay.com/a?x=abc"))
    }

    @Test
    fun `uppercase scheme fails`() {
        // startsWith 是大小写敏感的，符合“严格校验”的预期
        assertFalse(LinkValidator.isValid("HTTPS://auth.platorelay.com/a?d=abc"))
    }
}

/**
 * 接口返回 JSON 的解析单测。
 */
class BypassResultTest {

    @Test
    fun `parse full payload`() {
        val json = """
            {"author":"Shuang","key":"FREE_6974de9a48195b0e716221e8c40c393f","qq_group":"172622971"}
        """.trimIndent()

        val result = BypassResult.parse(json)

        assertEquals("Shuang", result.author)
        assertEquals("FREE_6974de9a48195b0e716221e8c40c393f", result.key)
        assertEquals("172622971", result.qqGroup)
        assertNull(result.error)
        assertTrue(result.isSuccess)
    }

    @Test
    fun `parse error payload`() {
        val json = """
            {"author":"Shuang","error":"链接格式无效 / Malformed link","key":null,"qq_group":"172622971"}
        """.trimIndent()

        val result = BypassResult.parse(json)

        assertFalse(result.isSuccess)
        assertNull(result.key)
        assertEquals("172622971", result.qqGroup)
        assertTrue(result.render().contains("错误信息"))
    }

    @Test
    fun `parse quota fields`() {
        val json = """
            {"author":"Shuang","error":"链接格式无效 / Malformed link","key":null,"qq_group":"172622971","remaining_seconds":null,"remaining_text":"公益剩余 89 条","quota_left":89}
        """.trimIndent()
        val result = BypassResult.parse(json)
        assertEquals("公益剩余 89 条", result.remainingText)
        assertEquals(89, result.quotaLeft)
    }

    @Test
    fun `parse missing quota fields yields null`() {
        val json = """{"author":"Shuang","key":"K","qq_group":"1"}"""
        val result = BypassResult.parse(json)
        assertNull(result.remainingText)
        assertNull(result.quotaLeft)
    }

    @Test
    fun `render includes all fields`() {
        val result = BypassResult(
            author = "Shuang",
            key = "FREE_key",
            qqGroup = "172622971",
            error = null
        )
        val text = result.render()
        assertTrue(text.contains("Shuang"))
        assertTrue(text.contains("FREE_key"))
        assertTrue(text.contains("172622971"))
    }
}
