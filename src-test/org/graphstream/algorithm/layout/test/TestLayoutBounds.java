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

import org.graphstream.algorithm.layout.Eades84Layout;
import org.graphstream.algorithm.layout.HierarchicalLayout;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.Replayable;
import org.graphstream.ui.geom.Point3;
import org.graphstream.ui.graphicGraph.GraphPosLengthUtils;
import org.graphstream.ui.layout.Layout;
import org.junit.Test;

/**
 * getLowPoint() and getHiPoint() are the bounds of the node positions. The
 * maximum started at Double.MIN_VALUE (the smallest positive double), and
 * Eades84Layout compared each position with the minimum instead of the
 * maximum.
 */
public class TestLayoutBounds {

	/** A binary tree of n nodes. */
	private static Graph tree(int n) {
		Graph g = new SingleGraph("g");
		for (int i = 0; i < n; i++)
			g.addNode("n" + i);
		for (int i = 1; i < n; i++)
			g.addEdge("e" + i, "n" + ((i - 1) / 2), "n" + i, true);
		return g;
	}

	private static void layout(Graph g, Layout layout, int steps) {
		Replayable.Controller rc = ((Replayable) g).getReplayController();
		rc.addSink(layout);
		rc.replay();
		layout.addAttributeSink(g);
		for (int i = 0; i < steps; i++)
			layout.compute();
	}

	/** Every node position lies within the bounds, and the bounds are reached. */
	private static void checkBounds(Graph g, Layout layout) {
		Point3 lo = layout.getLowPoint();
		Point3 hi = layout.getHiPoint();
		double maxx = Double.NEGATIVE_INFINITY, maxy = Double.NEGATIVE_INFINITY;
		double minx = Double.POSITIVE_INFINITY, miny = Double.POSITIVE_INFINITY;

		for (Node n : g) {
			double[] p = GraphPosLengthUtils.nodePosition(n);
			assertTrue(n.getId() + " x", p[0] >= lo.x && p[0] <= hi.x);
			assertTrue(n.getId() + " y", p[1] >= lo.y && p[1] <= hi.y);
			maxx = Math.max(maxx, p[0]);
			maxy = Math.max(maxy, p[1]);
			minx = Math.min(minx, p[0]);
			miny = Math.min(miny, p[1]);
		}

		assertEquals(maxx, hi.x, 0.0);
		assertEquals(maxy, hi.y, 0.0);
		assertEquals(minx, lo.x, 0.0);
		assertEquals(miny, lo.y, 0.0);
	}

	@Test
	public void hierarchicalSingleNode() {
		// The node is at x = 0: the maximum was Double.MIN_VALUE, not 0.
		Graph g = tree(1);
		HierarchicalLayout layout = new HierarchicalLayout();
		layout(g, layout, 1);
		checkBounds(g, layout);
	}

	@Test
	public void hierarchicalTree() {
		Graph g = tree(15);
		HierarchicalLayout layout = new HierarchicalLayout();
		layout(g, layout, 1);
		checkBounds(g, layout);
	}

	@Test
	public void eades() {
		Graph g = tree(15);
		Eades84Layout layout = new Eades84Layout();
		// Every particle moves at each step, so all positions are published.
		layout(g, layout, 20);
		checkBounds(g, layout);
	}
}
