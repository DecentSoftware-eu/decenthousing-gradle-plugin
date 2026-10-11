package me.zort.housing.gradle

/**
 * Shared shading configuration for the core plugins.
 *
 * <p>These lists are data, not build logic, and several places need the same copy: the shading
 * conventions that build the fat jars, and the task that checks expansion jars against them.
 * Keeping them in one class is what makes the relocation guard below meaningful.
 */
final class HousingShading {

    private HousingShading() {
    }

    /** Paths dropped from every fat jar. */
    static final List<String> JAR_EXCLUSIONS = [
            'META-INF/*.RSA',
            'META-INF/*.SF',
            'META-INF/*.DSA',
            // Build-time only; an annotation processor has no business in a runtime plugin jar.
            'META-INF/services/javax.annotation.processing.Processor',
            // Left behind by a dependency that ships its own pre-shaded SLF4J. It names a
            // provider class that is not in this jar, since SLF4J now comes from the server.
            'META-INF/services/org.slf4j.spi.SLF4JServiceProvider',
            'META-INF/maven/**'
    ].asImmutable()

    /**
     * The base every ABI relocation lands under. Fixed rather than per-plugin: expansions are
     * built separately and bake these names into their bytecode, so the target must not depend
     * on which core plugin loads them.
     *
     * <p>This is a frozen contract. Renaming it, or any suffix in {@link #ABI_RELOCATIONS},
     * breaks every expansion that was already built.
     */
    static final String ABI_RELOCATION_BASE = 'me.zort.housing.api.libs'

    /**
     * Libraries whose types genuinely cross the core/expansion boundary. Relocated identically
     * on both sides: the core bundles them, expansions only have their references rewritten.
     *
     * <p>Membership is evidence-based - a library belongs here only if a type actually crosses:
     * <ul>
     *   <li>{@code me.zort.containr} - appears in 36 core signatures expansions call.
     *   <li>{@code com.cryptomorin.xseries} - appears in 3.
     *   <li>{@code org.incendo.cloud} - appears in none, but core's AnnotationParser reflectively
     *       scans expansion classes for {@code @Command}, which is RUNTIME retention. A
     *       runtime-retention annotation is ABI even when it never appears in a signature; if the
     *       two sides disagree on its name the command silently never registers.
     * </ul>
     */
    static final Map<String, String> ABI_RELOCATIONS = [
            'com.cryptomorin.xseries': 'xseries',
            'me.zort.containr'       : 'containr',
            'me.zort.validationlib' : 'validationlib',
            'org.incendo.cloud'      : 'cloud',
            'net.wesjd.anvilgui'     : 'anvilgui',
    ].asImmutable()

    /**
     * Everything else: private to whoever bundles it. The core and each expansion may relocate
     * these under their own base and change versions independently without affecting each other.
     *
     * <p>Package prefix -> suffix under the owner's own relocation base.
     */
    static final Map<String, String> INTERNAL_RELOCATIONS = [
            'com.fasterxml.jackson'             : 'jackson',
            'com.github.juliarn.npclib'         : 'npclib',
            'com.rabbitmq'                      : 'rabbitmq',
            'de.tr7zw.changeme.nbtapi'          : 'nbtapi',
            'eu.decentsoftware.library'         : 'decentsoftware.library',
            'io.leangen.geantyref'              : 'geantyref',
            'io.minio'                          : 'minio',
            'io.papermc.lib'                    : 'papermc.lib',
            'jakarta.validation'                : 'jakarta.validation',
            'kotlin'                            : 'kotlin',
            'okhttp3'                           : 'okhttp3',
            'okio'                              : 'okio',
            'org.apache.commons.codec'          : 'apache.commons.codec',
            'org.apache.commons.compress'       : 'apache.commons.compress',
            'org.apache.commons.io'             : 'apache.commons.io',
            'org.apache.commons.pool2'          : 'apache.commons.pool2',
            'org.bouncycastle'                  : 'bouncycastle',
            'org.intellij.lang.annotations'     : 'intellij.lang.annotations',
            'org.jetbrains.annotations'         : 'jetbrains.annotations',
            'org.json'                          : 'json',
            'org.xerial.snappy'                 : 'snappy',
            'org.simpleframework.xml'           : 'simpleframework.xml',
            'redis.clients.jedis'               : 'jedis',
            'retrofit2'                         : 'retrofit2'
    ].asImmutable()

    /**
     * Artifacts the server already puts on the plugin classpath, so bundling them only
     * duplicates the server's copy. Verified against paper-api's pom (compile scope, via
     * adventure-bom 4.16.0) and the library set Paper 1.20.4 downloads into libraries/.
     *
     * <p>Deliberately NOT listed:
     * <ul>
     *   <li>{@code net.kyori:adventure-nbt} - Paper does not ship it, unlike the rest of the
     *       Adventure stack, so excluding it would break silently should anything pull it in.
     *   <li>{@code org.apache.commons.io/codec}, {@code io.leangen.geantyref} - Paper ships
     *       older versions than we resolve, so we keep bundling our own relocated copies
     *       rather than silently downgrading them. Neither crosses an API boundary with
     *       server-provided code, unlike Guava.
     * </ul>
     */
    static final List<String> SERVER_PROVIDED_DEPENDENCIES = [
            'com.google.code.findbugs:jsr305',
            'com.google.code.gson:gson',
            'com.google.errorprone:error_prone_annotations',
            'com.google.guava:guava',
            'com.google.guava:failureaccess',
            'com.google.guava:listenablefuture',
            'net.kyori:adventure-api',
            'net.kyori:adventure-key',
            'net.kyori:adventure-text-minimessage',
            'net.kyori:adventure-text-serializer-ansi',
            'net.kyori:adventure-text-serializer-gson',
            'net.kyori:adventure-text-serializer-json',
            'net.kyori:adventure-text-serializer-legacy',
            'net.kyori:adventure-text-serializer-plain',
            'net.kyori:ansi',
            'net.kyori:examination-api',
            'net.kyori:examination-string',
            'net.kyori:option',
            'org.apache.commons:commons-lang3',
            'org.checkerframework:checker-qual',
            'org.slf4j:slf4j-api'
    ].asImmutable()

    /**
     * Packages owned by the artifacts above. Relocating any of them is a bug: the classes are
     * not in our jar to rewrite, so every reference is rewritten to a package that nothing
     * provides (ClassNotFoundException), and where our code exchanges those types with the
     * server the two sides stop agreeing on them (AbstractMethodError).
     */
    static final List<String> SERVER_PROVIDED_PACKAGES = [
            'com.google.errorprone.annotations',
            'com.google.gson',
            'com.google.common',
            'com.google.thirdparty.publicsuffix',
            'javax.annotation',
            'net.kyori.adventure.text.minimessage',
            'net.kyori.adventure.text.serializer',
            'net.kyori.ansi',
            'net.kyori.examination',
            'net.kyori.option',
            'org.apache.commons.lang3',
            'org.checkerframework',
            'org.slf4j'
    ].asImmutable()

    /**
     * Relocated packages an expansion may reference without being relocated itself, with the
     * reason each resolves anyway. Anything else unrelocated in an expansion jar is a failure.
     */
    static final Map<String, String> EXPANSION_ABI_EXEMPTIONS = [
            'org.jetbrains.annotations'    : 'class-retention annotations, never loaded at runtime',
            'org.intellij.lang.annotations': 'class-retention annotations, never loaded at runtime'
    ].asImmutable()

    /** Every package that gets renamed, whichever base it lands under. */
    static Map<String, String> allRelocations() {
        Map<String, String> all = [:]
        all.putAll(ABI_RELOCATIONS)
        all.putAll(INTERNAL_RELOCATIONS)
        return all
    }

    /**
     * Checks the relocation data for internal contradictions. Returns the offending entries
     * grouped by the rule they break, empty when consistent.
     */
    static Map<String, List<String>> findWronglyRelocated() {
        Map<String, List<String>> problems = [:]

        // The server owns these names; renaming them breaks interop with server-provided code,
        // which is how relocating Guava silently stopped npc-lib talking to ProtocolLib.
        List<String> serverOwned = allRelocations().keySet().findAll { String relocated ->
            SERVER_PROVIDED_PACKAGES.any {
                relocated == it || relocated.startsWith("${it}.") || it.startsWith("${relocated}.")
            }
        }.sort()
        if (!serverOwned.isEmpty()) {
            problems['Server-provided packages must not be relocated'] = serverOwned
        }

        // An ABI package relocated under a per-plugin base would differ between the core and an
        // expansion, which is exactly the disagreement the fixed base exists to prevent.
        List<String> abiAsInternal = INTERNAL_RELOCATIONS.keySet().findAll { String relocated ->
            ABI_RELOCATIONS.containsKey(relocated)
        }.sort()
        if (!abiAsInternal.isEmpty()) {
            problems['ABI packages must be relocated under the ABI base, not per-plugin'] = abiAsInternal
        }

        return problems
    }
}