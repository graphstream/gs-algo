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

import static org.junit.Assert.assertTrue;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import org.graphstream.algorithm.generator.URLGenerator;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;

import com.sun.net.httpserver.HttpServer;

public class TestURLGenerator {

	/**
	 * The page is read until its end, even when its body arrives after the
	 * headers (pages used to be read only while reader.ready() was true, so such
	 * a page looked empty and its links were lost).
	 */
	@Test(timeout = 20000)
	public void testBodyArrivingAfterHeaders() throws Exception {
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		int port = server.getAddress().getPort();
		String base = "http://127.0.0.1:" + port;

		server.createContext("/slow", ex -> {
			byte[] first = "<html><body>\n".getBytes(StandardCharsets.UTF_8);
			byte[] rest = ("<a href=\"" + base + "/target\">x</a></body></html>").getBytes(StandardCharsets.UTF_8);
			ex.getResponseHeaders().set("Content-Type", "text/html");
			ex.sendResponseHeaders(200, first.length + rest.length);
			OutputStream os = ex.getResponseBody();
			os.write(first);
			os.flush(); // headers and the first line of the page are sent now
			try {
				Thread.sleep(300); // the rest arrives later
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			os.write(rest);
			os.close();
		});
		server.start();

		try {
			URLGenerator gen = new URLGenerator(base + "/slow");
			gen.setMode(URLGenerator.Mode.PATH);
			gen.setThreadCount(1);
			Graph g = new SingleGraph("g");
			gen.addSink(g);
			gen.begin();
			gen.nextEvents();
			gen.end();

			assertTrue("link not found, nodes: " + g.nodes().map(n -> n.getId()).reduce((a, b) -> a + ", " + b).orElse("none"),
					g.nodes().anyMatch(n -> n.getId().endsWith("/target")));
		} finally {
			server.stop(0);
		}
	}
}
