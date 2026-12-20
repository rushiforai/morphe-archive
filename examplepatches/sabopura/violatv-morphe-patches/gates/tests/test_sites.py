import pathlib
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import sites  # noqa: E402


class Sites(unittest.TestCase):
    def test_shipped_extension_passes_sites_check_and_lists_tls_socket_in_network(self):
        self.assertEqual([], sites.check_problems(sites.SOURCE))
        self.assertEqual(0, sites.main(["sites.py", "--check"]))
        found = sites.sites(sites.SOURCE)
        tls_entries = [item for item in found if item[0] == "network" and "CloudAsr.java:" in item[1] and "createSocket" in item[2]]
        self.assertEqual(1, len(tls_entries), tls_entries)
        self.assertIn("hostname verification yes", tls_entries[0][3])

    def test_tls_socket_with_https_endpoint_identification_passes_and_declarations_or_comments_do_not_false_fail(self):
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            (root / "GoodTls.java").write_text(
                "import javax.net.ssl.SSLSocket;\n"
                "import javax.net.ssl.SSLSocketFactory;\n"
                "import javax.net.ssl.SSLParameters;\n"
                "class GoodTls {\n"
                "    private SSLSocket cached;\n"
                "    /* Block comment mentioning createSocket() and (SSLSocket) cast */\n"
                "    String literal = \"factory.createSocket()\";\n"
                "    void closeOnly(SSLSocket existing) throws Exception { if (existing != null) existing.close(); }\n"
                "    SSLSocket open(String host) throws Exception {\n"
                "        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();\n"
                "        SSLSocket sock = (SSLSocket) factory.createSocket(host, 443);\n"
                "        sock.setSoTimeout(15000);\n"
                "        SSLParameters params = sock.getSSLParameters();\n"
                "        params.setEndpointIdentificationAlgorithm(\"HTTPS\");\n"
                "        sock.setSSLParameters(params);\n"
                "        sock.startHandshake();\n"
                "        return sock;\n"
                "    }\n"
                "}\n",
                encoding="utf-8",
            )
            self.assertEqual([], sites.check_problems(root))

    def test_create_socket_without_https_endpoint_identification_or_set_ssl_parameters_fails_method_scoped_check(self):
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            (root / "UnverifiedCreate.java").write_text(
                "class UnverifiedCreate {\n"
                "    Object open(javax.net.ssl.SSLSocketFactory factory) throws Exception {\n"
                "        Object sock = factory.createSocket();\n"
                "        // params.setEndpointIdentificationAlgorithm(\"HTTPS\");\n"
                "        // sock.setSSLParameters(params);\n"
                "        return sock;\n"
                "    }\n"
                "    void siblingMethodHasVerification(javax.net.ssl.SSLSocket other) {\n"
                "        javax.net.ssl.SSLParameters params = other.getSSLParameters();\n"
                "        params.setEndpointIdentificationAlgorithm(\"HTTPS\");\n"
                "        other.setSSLParameters(params);\n"
                "    }\n"
                "}\n",
                encoding="utf-8",
            )
            problems = sites.check_problems(root)
            self.assertEqual(
                ['UnverifiedCreate.java:3: SSLSocket/createSocket without setEndpointIdentificationAlgorithm("HTTPS") and setSSLParameters'],
                problems,
            )
            with mock.patch.object(sites, "SOURCE", root):
                self.assertEqual(1, sites.main(["sites.py", "--check"]))

    def test_missing_set_ssl_parameters_or_empty_algorithm_fails_check(self):
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            (root / "EmptyAlgo.java").write_text(
                "class EmptyAlgo {\n"
                "    void wrap(Object raw) throws Exception {\n"
                "        SSLSocket sock = (SSLSocket) raw;\n"
                "        SSLParameters params = sock.getSSLParameters();\n"
                "        params.setEndpointIdentificationAlgorithm(\"\");\n"
                "        sock.setSSLParameters(params);\n"
                "    }\n"
                "    void forgotApply(javax.net.ssl.SSLSocketFactory factory) throws Exception {\n"
                "        SSLSocket sock = (SSLSocket) factory.createSocket();\n"
                "        SSLParameters params = sock.getSSLParameters();\n"
                "        params.setEndpointIdentificationAlgorithm(\"HTTPS\");\n"
                "    }\n"
                "}\n",
                encoding="utf-8",
            )
            problems = sites.check_problems(root)
            self.assertEqual(
                [
                    'EmptyAlgo.java:3: SSLSocket/createSocket without setEndpointIdentificationAlgorithm("HTTPS") and setSSLParameters',
                    'EmptyAlgo.java:9: SSLSocket/createSocket without setEndpointIdentificationAlgorithm("HTTPS") and setSSLParameters',
                ],
                problems,
            )

    def test_sibling_open_connection_with_timeouts_does_not_hide_missing_timeouts_in_another_method(self):
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            (root / "MixedHttp.java").write_text(
                "class MixedHttp {\n"
                "    void good(java.net.URL u) throws Exception {\n"
                "        java.net.HttpURLConnection c = (java.net.HttpURLConnection) u.openConnection();\n"
                "        c.setConnectTimeout(1000);\n"
                "        c.setReadTimeout(1000);\n"
                "    }\n"
                "    void bad(java.net.URL u) throws Exception {\n"
                "        java.net.HttpURLConnection c = (java.net.HttpURLConnection) u.openConnection();\n"
                "        c.getInputStream();\n"
                "    }\n"
                "}\n",
                encoding="utf-8",
            )
            self.assertEqual(
                ["MixedHttp.java:8: openConnection without both connect and read timeouts"],
                sites.check_problems(root),
            )


if __name__ == "__main__":
    unittest.main()
