/*
 * This file is part of GraphStream <http://graphstream-project.org>.
 * 
 * GraphStream is a library whose purpose is to handle static or dynamic
 * graph, create them from scratch, file or any source and display them.
 * 
 * This program is free software distributed under the terms of two licenses, the
 * CeCILL-C license that fits European law, and the GNU Lesser General Public
 * License. You can  use, modify and/ or redistribute the software under the terms
 * of the CeCILL-C license as circulated by CEA, CNRS and INRIA at the following
 * URL <http://www.cecill.info> or under the terms of the GNU LGPL as published by
 * the Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE.  See the GNU Lesser General Public License for more details.
 * 
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * 
 * The fact that you are presently reading this means that you have had
 * knowledge of the CeCILL-C and LGPL licenses and that you accept their terms.
 */
package org.graphstream.algorithm.generator.test;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.graphstream.algorithm.generator.URLGenerator;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;

import com.sun.net.httpserver.HttpServer;

/**
 * Pages are decoded with the charset of their Content-Type header, or UTF-8 if
 * there is none, whatever the default charset of the JVM. The check runs in a
 * child JVM started with {@code -Dfile.encoding=ISO-8859-1}.
 */
public class TestURLGeneratorEncoding {

	@Test(timeout = 60000)
	public void testPageCharset() throws Exception {
		String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
		ProcessBuilder pb = new ProcessBuilder(java, "-Dfile.encoding=ISO-8859-1", "-cp",
				System.getProperty("java.class.path"), Child.class.getName());
		pb.redirectErrorStream(true);
		Process p = pb.start();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (InputStream in = p.getInputStream()) {
			byte[] buf = new byte[4096];
			int n;
			while ((n = in.read(buf)) > 0)
				out.write(buf, 0, n);
		}
		p.waitFor(50, TimeUnit.SECONDS);
		String log = new String(out.toByteArray(), StandardCharsets.UTF_8);
		assertEquals("child JVM output:\n" + log, 0, p.exitValue());
	}

	public static class Child {
		public static void main(String[] args) throws Exception {
			List<String> failures = new ArrayList<>();
			HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
			int port = server.getAddress().getPort();
			String base = "http://127.0.0.1:" + port;

			// No charset in the header: UTF-8.
			serve(server, "/utf8", "text/html", "<a href=\"" + base + "/café_漢\">x</a>",
					StandardCharsets.UTF_8);
			// Charset in the header: honoured.
			serve(server, "/latin", "text/html; charset=ISO-8859-1",
					"<a href=\"" + base + "/naïve\">x</a>", StandardCharsets.ISO_8859_1);
			server.start();

			try {
				check(failures, base + "/utf8", "/café_漢");
				check(failures, base + "/latin", "/naïve");
			} finally {
				server.stop(0);
			}

			for (String f : failures)
				System.out.println("FAIL " + f);
			System.exit(failures.isEmpty() ? 0 : 1);
		}

		static void serve(HttpServer server, String path, String contentType, String body, Charset cs) {
			server.createContext(path, ex -> {
				byte[] bytes = body.getBytes(cs);
				ex.getResponseHeaders().set("Content-Type", contentType);
				ex.sendResponseHeaders(200, bytes.length);
				try (OutputStream os = ex.getResponseBody()) {
					os.write(bytes);
				}
			});
		}

		static void check(List<String> failures, String start, String expectedPath) {
			URLGenerator gen = new URLGenerator(start);
			gen.setMode(URLGenerator.Mode.PATH);
			gen.setThreadCount(1);
			Graph g = new SingleGraph("g");
			gen.addSink(g);
			gen.begin();
			gen.nextEvents();
			gen.end();

			if (g.nodes().noneMatch(n -> n.getId().endsWith(expectedPath)))
				failures.add(start + ": no node ending with " + expectedPath + ", got "
						+ g.nodes().map(n -> n.getId()).reduce((a, b) -> a + ", " + b).orElse("none"));
		}
	}
}
