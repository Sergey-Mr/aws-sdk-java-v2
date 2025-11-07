/*
 * Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  http://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 */

package software.amazon.awssdk.http.urlconnection;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ProxyConfigurationTest {

    @AfterAll
    public static void cleanup() {
        clearProxyProperties();
    }

    private static void clearProxyProperties() {
        System.clearProperty("http.proxyHost");
        System.clearProperty("http.proxyPort");
        System.clearProperty("http.nonProxyHosts");
        System.clearProperty("http.proxyUser");
        System.clearProperty("http.proxyPassword");
    }

    @BeforeEach
    public void setup() {
        clearProxyProperties();
    }

    @Test
    void testEndpointValues_SystemPropertyEnabled() {
        String host = "foo.com";
        int port = 7777;
        System.setProperty("http.proxyHost", host);
        System.setProperty("http.proxyPort", Integer.toString(port));

        ProxyConfiguration.Builder builder = ProxyConfiguration.builder().useSystemPropertyValues(true);
        ProxyConfiguration config = builder.build();

        assertThat(config.host()).isEqualTo(host);
        assertThat(config.port()).isEqualTo(port);
        assertThat(config.scheme()).isEqualTo("http");
    }

    @Test
    void testEndpointValues_SystemPropertyDisabled() {
        ProxyConfiguration.Builder builder = ProxyConfiguration.builder()
                                                      .endpoint(URI.create("http://localhost:1234"))
                                                      .useSystemPropertyValues(Boolean.FALSE);
        ProxyConfiguration config = builder.build();

        assertThat(config.host()).isEqualTo("localhost");
        assertThat(config.port()).isEqualTo(1234);
        assertThat(config.scheme()).isEqualTo("http");
    }

    @Test
    void testProxyConfigurationWithSystemPropertyDisabled() throws Exception {
        Set<String> nonProxyHosts = new HashSet<>();
        nonProxyHosts.add("foo.com");

        // system property should not be used
        System.setProperty("http.proxyHost", "foo.com");
        System.setProperty("http.proxyPort", "5555");
        System.setProperty("http.nonProxyHosts", "bar.com");
        System.setProperty("http.proxyUser", "user");

        URI endpoint = URI.create("http://localhost:1234");
        ProxyConfiguration.Builder builder = ProxyConfiguration.builder()
                                                      .endpoint(endpoint)
                                                      .nonProxyHosts(nonProxyHosts)
                                                      .useSystemPropertyValues(Boolean.FALSE);
        ProxyConfiguration config = builder.build();

        assertThat(config.host()).isEqualTo("localhost");
        assertThat(config.port()).isEqualTo(1234);
        assertThat(config.nonProxyHosts()).isEqualTo(nonProxyHosts);
        assertThat(config.username()).isNull();
    }

    @Test
    void testProxyConfigurationWithSystemPropertyEnabled() throws Exception {
        Set<String> nonProxyHosts = new HashSet<>();
        nonProxyHosts.add("foo.com");

        // system property should be used
        System.setProperty("http.proxyHost", "foo.com");
        System.setProperty("http.proxyPort", "5555");
        System.setProperty("http.nonProxyHosts", "bar.com");
        System.setProperty("http.proxyUser", "user");

        ProxyConfiguration.Builder builder = ProxyConfiguration.builder()
                                                      .nonProxyHosts(nonProxyHosts);
        ProxyConfiguration config = builder.build();

        assertThat(config.nonProxyHosts()).isEqualTo(nonProxyHosts);
        assertThat(config.host()).isEqualTo("foo.com");
        assertThat(config.username()).isEqualTo("user");
    }

    @Test
    void testProxyConfigurationWithoutNonProxyHosts_toBuilder_shouldNotThrowNPE() {
        URI endpoint = URI.create("http://localhost:4321");
        ProxyConfiguration.Builder builder = ProxyConfiguration.builder()
                              .endpoint(endpoint)
                              .username("username")
                              .password("password")
                              .useSystemPropertyValues(false);
        ProxyConfiguration proxyConfiguration = builder.build();

        ProxyConfiguration.Builder rebuilder = proxyConfiguration.toBuilder();
        assertThat(rebuilder).isNotNull();

        // Actually use the rebuilder to verify it works correctly
        ProxyConfiguration rebuilt = rebuilder.username("newuser").build();
        assertThat(rebuilt.username()).isEqualTo("newuser");
        assertThat(rebuilt.password()).isEqualTo("password");
        assertThat(rebuilt.host()).isEqualTo("localhost");
        assertThat(rebuilt.port()).isEqualTo(4321);
    }
}
