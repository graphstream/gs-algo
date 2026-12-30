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
package org.graphstream.algorithm.layout.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.graphstream.algorithm.layout.HierarchicalLayout;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.Replayable;
import org.graphstream.ui.graphicGraph.GraphPosLengthUtils;
import org.junit.Test;

/**
 * {@link HierarchicalLayout#clear()} forgets the graph, so that the same layout
 * can receive the graph again (issue graphstream/gs-core#205).
 */
public class TestHierarchicalLayout {

	private static Graph tree() {
		Graph g = new SingleGraph("g");
		g.addNode("A");
		g.addNode("B");
		g.addNode("C");
		g.addEdge("AB", "A", "B", true);
		g.addEdge("AC", "A", "C", true);
		return g;
	}

	/** Sends the whole graph to the layout, as a new LayoutRunner does. */
	private static void replay(Graph g, HierarchicalLayout layout) {
		Replayable.Controller rc = ((Replayable) g).getReplayController();
		rc.addSink(layout);
		rc.replay();
	}

	@Test
	public void graphCanBeSentAgainAfterClear() {
		Graph g = tree();
		HierarchicalLayout layout = new HierarchicalLayout();
		layout.setRoots("A");

		replay(g, layout);
		layout.compute();

		layout.clear();
		replay(g, layout); // threw IdAlreadyInUseException
		layout.addAttributeSink(g);
		layout.compute();

		for (String id : new String[] { "A", "B", "C" })
			assertTrue(id, g.getNode(id).hasAttribute("xyz") || g.getNode(id).hasAttribute("xy"));

		double[] a = GraphPosLengthUtils.nodePosition(g, "A");
		double[] b = GraphPosLengthUtils.nodePosition(g, "B");
		double[] c = GraphPosLengthUtils.nodePosition(g, "C");
		// B and C, children of the root A, are on the same level.
		assertEquals(b[1], c[1], 1e-9);
		assertTrue(a[1] != b[1]);
	}

	@Test
	public void clearForgetsRemovedElements() {
		Graph g = tree();
		HierarchicalLayout layout = new HierarchicalLayout();
		replay(g, layout);

		layout.clear();
		g.removeNode("C");
		replay(g, layout);
		layout.addAttributeSink(g);
		layout.compute();

		assertEquals(2, g.getNodeCount());
	}
}
