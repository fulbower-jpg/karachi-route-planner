// Karachi Route Planner — Interactive Browser Simulator
// Mirrors the Java 21 / JavaFX project data structures and algorithms.

// ==========================================
// 1. Custom Data Structures
// ==========================================

// Singly Linked List
class MyLinkedList {
    constructor() {
        this.head = null;
        this.tail = null;
        this._size = 0;
    }

    add(item) {
        const node = { data: item, next: null };
        if (!this.head) {
            this.head = node;
            this.tail = node;
        } else {
            this.tail.next = node;
            this.tail = node;
        }
        this._size++;
    }

    addFirst(item) {
        const node = { data: item, next: null };
        if (!this.head) {
            this.head = node;
            this.tail = node;
        } else {
            node.next = this.head;
            this.head = node;
        }
        this._size++;
    }

    removeFirst() {
        if (!this.head) throw new Error("List is empty");
        const data = this.head.data;
        this.head = this.head.next;
        if (!this.head) this.tail = null;
        this._size--;
        return data;
    }

    remove(item) {
        if (!this.head) return false;
        if (this.head.data === item) {
            this.head = this.head.next;
            if (!this.head) this.tail = null;
            this._size--;
            return true;
        }
        let curr = this.head;
        while (curr.next) {
            if (curr.next.data === item) {
                if (curr.next === this.tail) this.tail = curr;
                curr.next = curr.next.next;
                this._size--;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    get(index) {
        if (index < 0 || index >= this._size) throw new RangeError("Index out of bounds");
        let curr = this.head;
        for (let i = 0; i < index; i++) curr = curr.next;
        return curr.data;
    }

    size() { return this._size; }
    isEmpty() { return this._size === 0; }

    toArray() {
        const arr = [];
        let curr = this.head;
        while (curr) {
            arr.push(curr.data);
            curr = curr.next;
        }
        return arr;
    }
}

// Stack (LIFO) built on MyLinkedList
class MyStack {
    constructor() { this.list = new MyLinkedList(); }
    push(item) { this.list.addFirst(item); }
    pop() { return this.list.removeFirst(); }
    isEmpty() { return this.list.isEmpty(); }
    size() { return this.list.size(); }
}

// Queue (FIFO) built on MyLinkedList
class MyQueue {
    constructor() { this.list = new MyLinkedList(); }
    enqueue(item) { this.list.add(item); }
    dequeue() { return this.list.removeFirst(); }
    isEmpty() { return this.list.isEmpty(); }
    size() { return this.list.size(); }
}

// Array-based Min-Heap (Priority Queue) for Dijkstra
class MinHeap {
    constructor() { this.heap = []; }
    insert(id, priority) {
        this.heap.push({ id, priority });
        this._bubbleUp(this.heap.length - 1);
    }
    extractMin() {
        if (this.heap.length === 0) throw new Error("MinHeap is empty");
        const min = this.heap[0];
        const last = this.heap.pop();
        if (this.heap.length > 0) {
            this.heap[0] = last;
            this._bubbleDown(0);
        }
        return min;
    }
    isEmpty() { return this.heap.length === 0; }
    _bubbleUp(i) {
        while (i > 0) {
            const p = Math.floor((i - 1) / 2);
            if (this.heap[i].priority < this.heap[p].priority) {
                [this.heap[i], this.heap[p]] = [this.heap[p], this.heap[i]];
                i = p;
            } else break;
        }
    }
    _bubbleDown(i) {
        const n = this.heap.length;
        while (i < n) {
            const l = 2 * i + 1;
            const r = 2 * i + 2;
            let smallest = i;
            if (l < n && this.heap[l].priority < this.heap[smallest].priority) smallest = l;
            if (r < n && this.heap[r].priority < this.heap[smallest].priority) smallest = r;
            if (smallest !== i) {
                [this.heap[i], this.heap[smallest]] = [this.heap[smallest], this.heap[i]];
                i = smallest;
            } else break;
        }
    }
}

// Hash Table with Separate Chaining
class MyHashTable {
    constructor(capacity = 16) {
        this.buckets = new Array(capacity).fill(null);
        this._size = 0;
    }

    _hash(key) {
        const str = String(key);
        let h = 0;
        for (let i = 0; i < str.length; i++) {
            h = (h * 31 + str.charCodeAt(i)) | 0;
        }
        return Math.abs(h % this.buckets.length);
    }

    put(key, value) {
        const idx = this._hash(key);
        let curr = this.buckets[idx];
        while (curr) {
            if (curr.key === key) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }
        this.buckets[idx] = { key, value, next: this.buckets[idx] };
        this._size++;
        if (this._size / this.buckets.length >= 0.75) {
            this._resize();
        }
    }

    get(key) {
        const idx = this._hash(key);
        let curr = this.buckets[idx];
        while (curr) {
            if (curr.key === key) return curr.value;
            curr = curr.next;
        }
        return null;
    }

    containsKey(key) {
        return this.get(key) !== null;
    }

    _resize() {
        const old = this.buckets;
        this.buckets = new Array(old.length * 2).fill(null);
        this._size = 0;
        for (const head of old) {
            let curr = head;
            while (curr) {
                this.put(curr.key, curr.value);
                curr = curr.next;
            }
        }
    }
}

// Trie (Prefix Tree) for Autocomplete
class Trie {
    constructor() {
        this.root = { children: new Array(128).fill(null), isEnd: false, originalName: null };
    }

    insert(name) {
        if (!name || !name.trim()) return;
        const clean = name.trim();
        const lower = clean.toLowerCase();
        let curr = this.root;
        for (let i = 0; i < lower.length; i++) {
            const code = lower.charCodeAt(i);
            if (code >= 128) continue;
            if (!curr.children[code]) {
                curr.children[code] = { children: new Array(128).fill(null), isEnd: false, originalName: null };
            }
            curr = curr.children[code];
        }
        curr.isEnd = true;
        curr.originalName = clean;
    }

    getWordsWithPrefix(prefix) {
        const results = [];
        if (prefix == null) return results;
        const lower = prefix.trim().toLowerCase();
        let curr = this.root;
        for (let i = 0; i < lower.length; i++) {
            const code = lower.charCodeAt(i);
            if (code >= 128 || !curr.children[code]) return results;
            curr = curr.children[code];
        }
        this._collect(curr, results);
        return results;
    }

    _collect(node, results) {
        if (!node) return;
        if (node.isEnd && node.originalName) results.push(node.originalName);
        for (let i = 0; i < 128; i++) {
            if (node.children[i]) this._collect(node.children[i], results);
        }
    }
}

// Binary Search Tree (BST) for alphabetical sorting & lookup
class BST {
    constructor() { this.root = null; }

    insert(name, area) {
        this.root = this._insertRec(this.root, name.trim(), area);
    }

    _insertRec(node, key, area) {
        if (!node) return { key, area, left: null, right: null };
        const cmp = key.toLowerCase().localeCompare(node.key.toLowerCase());
        if (cmp < 0) node.left = this._insertRec(node.left, key, area);
        else if (cmp > 0) node.right = this._insertRec(node.right, key, area);
        else node.area = area;
        return node;
    }

    search(name) {
        let curr = this.root;
        const target = name.trim().toLowerCase();
        while (curr) {
            const cmp = target.localeCompare(curr.key.toLowerCase());
            if (cmp === 0) return curr.area;
            curr = cmp < 0 ? curr.left : curr.right;
        }
        return null;
    }

    inorderTraversal() {
        const list = [];
        const walk = (n) => {
            if (!n) return;
            walk(n.left);
            list.push(n.area);
            walk(n.right);
        };
        walk(this.root);
        return list;
    }
}

// Adjacency List Graph
class Graph {
    constructor() {
        this.allAreas = [];
        this.allRoads = [];
        this.idTable = new MyHashTable();
        this.nameTable = new MyHashTable();
        this.adj = new MyHashTable();
    }

    addArea(area) {
        this.allAreas.push(area);
        this.idTable.put(area.id, area);
        this.nameTable.put(area.name.toLowerCase(), area);
        this.adj.put(area.id, []);
    }

    addRoad(fromId, toId, distance) {
        const from = this.getArea(fromId);
        const to = this.getArea(toId);
        if (!from || !to) return;

        const fwd = { from, to, distance, blocked: false };
        const bwd = { from: to, to: from, distance, blocked: false };
        this.adj.get(fromId).push(fwd);
        this.adj.get(toId).push(bwd);
        this.allRoads.push(fwd);
    }

    getArea(id) { return this.idTable.get(id); }
    getAreaByName(name) { return name ? this.nameTable.get(name.trim().toLowerCase()) : null; }
    getNeighbors(id) { return this.adj.get(id) || []; }

    setRoadBlocked(id1, id2, blocked) {
        let changed = false;
        for (const r of this.getNeighbors(id1)) {
            if (r.to.id === id2) { r.blocked = blocked; changed = true; }
        }
        for (const r of this.getNeighbors(id2)) {
            if (r.to.id === id1) { r.blocked = blocked; changed = true; }
        }
        for (const r of this.allRoads) {
            if ((r.from.id === id1 && r.to.id === id2) || (r.from.id === id2 && r.to.id === id1)) {
                r.blocked = blocked;
            }
        }
        return changed;
    }

    unblockAllRoads() {
        for (const r of this.allRoads) r.blocked = false;
        for (const a of this.allAreas) {
            for (const r of this.getNeighbors(a.id)) r.blocked = false;
        }
    }
}

// ==========================================
// 2. Algorithms (Dijkstra, BFS, DFS, MergeSort)
// ==========================================

function formatRoutePath(path) {
    if (!path || path.length === 0) return "No route found";
    return path.map(a => a.name).join(" > ");
}

function runDijkstra(graph, startId, endId) {
    const startArea = graph.getArea(startId);
    const endArea = graph.getArea(endId);
    if (!startArea || !endArea) return { found: false, path: [], totalDistance: 0, stops: 0, visitedOrder: [] };

    const pq = new MinHeap();
    const distTo = new MyHashTable();
    const edgeTo = new MyHashTable();
    const settled = new MyHashTable();
    const visitedOrder = [];

    distTo.put(startId, 0);
    pq.insert(startId, 0);
    let reached = false;

    while (!pq.isEmpty()) {
        const { id: currId, priority: currDist } = pq.extractMin();
        if (settled.containsKey(currId)) continue;
        const best = distTo.get(currId);
        if (best !== null && currDist > best) continue;

        settled.put(currId, true);
        visitedOrder.push(graph.getArea(currId));

        if (currId === endId) { reached = true; break; }

        for (const road of graph.getNeighbors(currId)) {
            if (road.blocked) continue;
            const nextId = road.to.id;
            if (settled.containsKey(nextId)) continue;

            const newDist = currDist + road.distance;
            const oldDist = distTo.get(nextId);
            if (oldDist === null || newDist < oldDist) {
                distTo.put(nextId, newDist);
                edgeTo.put(nextId, road);
                pq.insert(nextId, newDist);
            }
        }
    }

    if (!reached) return { found: false, path: [], totalDistance: 0, stops: 0, visitedOrder };

    const path = [];
    let curr = endId;
    while (curr !== startId) {
        const r = edgeTo.get(curr);
        path.unshift(r.to);
        curr = r.from.id;
    }
    path.unshift(startArea);

    return {
        found: true,
        path,
        totalDistance: distTo.get(endId),
        stops: Math.max(0, path.length - 1),
        visitedOrder
    };
}

function runBfs(graph, startId, endId) {
    const startArea = graph.getArea(startId);
    const endArea = graph.getArea(endId);
    if (!startArea || !endArea) return { found: false, path: [], totalDistance: 0, stops: 0, visitedOrder: [] };

    const queue = new MyQueue();
    const visited = new MyHashTable();
    const edgeTo = new MyHashTable();
    const visitedOrder = [];

    queue.enqueue(startId);
    visited.put(startId, true);
    visitedOrder.push(startArea);
    let reached = false;

    while (!queue.isEmpty()) {
        const currId = queue.dequeue();
        if (currId === endId) { reached = true; break; }

        for (const road of graph.getNeighbors(currId)) {
            if (road.blocked) continue;
            const nextId = road.to.id;
            if (!visited.containsKey(nextId)) {
                visited.put(nextId, true);
                visitedOrder.push(road.to);
                edgeTo.put(nextId, road);
                queue.enqueue(nextId);
                if (nextId === endId) { reached = true; break; }
            }
        }
        if (reached) break;
    }

    if (!reached) return { found: false, path: [], totalDistance: 0, stops: 0, visitedOrder };

    const path = [];
    let totalDistance = 0;
    let curr = endId;
    while (curr !== startId) {
        const r = edgeTo.get(curr);
        path.unshift(r.to);
        totalDistance += r.distance;
        curr = r.from.id;
    }
    path.unshift(startArea);

    return {
        found: true,
        path,
        totalDistance,
        stops: Math.max(0, path.length - 1),
        visitedOrder
    };
}

function runDfsAllRoutes(graph, startId, endId, maxRoutes = 20, maxDepth = 12) {
    const startArea = graph.getArea(startId);
    const endArea = graph.getArea(endId);
    if (!startArea || !endArea) return [];

    const routes = [];
    const onPath = new MyHashTable();
    const currentPath = [startArea];
    const visitedOrder = [startArea];
    onPath.put(startId, true);

    function backtrack(currId, dist) {
        if (routes.length >= maxRoutes) return;
        if (currId === endId) {
            routes.push({
                found: true,
                path: [...currentPath],
                totalDistance: dist,
                stops: Math.max(0, currentPath.length - 1),
                visitedOrder: [...visitedOrder]
            });
            return;
        }
        if (currentPath.length >= maxDepth) return;

        for (const road of graph.getNeighbors(currId)) {
            if (road.blocked) continue;
            const nextId = road.to.id;
            if (!onPath.containsKey(nextId)) {
                onPath.put(nextId, true);
                currentPath.push(road.to);
                visitedOrder.push(road.to);
                backtrack(nextId, dist + road.distance);
                currentPath.pop();
                onPath.put(nextId, null);
            }
            if (routes.length >= maxRoutes) break;
        }
    }

    backtrack(startId, 0);
    return routes;
}

// Merge Sort for DFS Routes
function mergeSortRoutes(routes, criteria) {
    if (routes.length <= 1) return [...routes];
    const mid = Math.floor(routes.length / 2);
    const left = mergeSortRoutes(routes.slice(0, mid), criteria);
    const right = mergeSortRoutes(routes.slice(mid), criteria);

    const merged = [];
    let i = 0, j = 0;
    while (i < left.length && j < right.length) {
        const takeLeft = criteria === "distance"
            ? left[i].totalDistance <= right[j].totalDistance
            : left[i].stops <= right[j].stops;
        merged.push(takeLeft ? left[i++] : right[j++]);
    }
    while (i < left.length) merged.push(left[i++]);
    while (j < right.length) merged.push(right[j++]);
    return merged;
}

// ==========================================
// 3. Map Data Loading (with fallback)
// ==========================================

const FALLBACK_AREAS_TXT = `1|Kemari|140|560
2|Karachi Port|220|530
3|Clifton|340|590
4|DHA|460|600
5|Defence Phase 8|580|630
6|Lyari|250|450
7|Saddar|360|480
8|PECHS|460|460
9|Tariq Road|500|420
10|Bahadurabad|530|380
11|Shahrah-e-Faisal|600|470
12|Nazimabad|340|340
13|North Nazimabad|350|250
14|FB Area|460|300
15|Gulshan Chowrangi|560|320
16|Gulshan-e-Iqbal|560|260
17|Sohrab Goth|560|170
18|Orangi Town|220|270
19|Surjani Town|360|100
20|Gulistan-e-Johar|700|280
21|Airport|770|360
22|Model Colony|860|340
23|Malir|880|430
24|Korangi|720|530
25|Landhi|860|540`;

const FALLBACK_ROADS_TXT = `1|2|4
1|6|6
2|6|4
2|7|5
3|2|6
3|7|4
3|4|5
4|5|6
5|3|8
4|11|7
4|24|8
6|7|4
6|12|7
6|18|8
7|8|5
7|12|6
8|9|2
8|10|3
8|11|3
9|10|2
9|11|3
10|14|5
10|15|4
11|21|8
11|24|7
12|13|4
12|14|4
12|18|6
13|14|4
13|18|5
13|19|9
14|16|4
14|17|5
15|16|3
15|17|4
15|20|5
16|17|4
16|20|6
17|19|10
17|20|7
18|19|8
20|21|5
20|22|6
21|22|4
21|23|5
22|23|4
23|25|6
24|25|6`;

async function loadTextOrFallback(paths, fallback) {
    for (const p of paths) {
        try {
            const resp = await fetch(p);
            if (resp.ok) return await resp.text();
        } catch (_) { /* ignore when opened on file:// */ }
    }
    return fallback;
}

function buildGraphFromText(areasTxt, roadsTxt) {
    const graph = new Graph();
    for (const rawLine of areasTxt.split(/\r?\n/)) {
        const line = rawLine.trim();
        if (!line || line.startsWith("#")) continue;
        const [idStr, name, xStr, yStr] = line.split("|");
        graph.addArea({
            id: parseInt(idStr.trim(), 10),
            name: name.trim(),
            x: parseFloat(xStr.trim()),
            y: parseFloat(yStr.trim())
        });
    }
    for (const rawLine of roadsTxt.split(/\r?\n/)) {
        const line = rawLine.trim();
        if (!line || line.startsWith("#")) continue;
        const [fromStr, toStr, distStr] = line.split("|");
        graph.addRoad(
            parseInt(fromStr.trim(), 10),
            parseInt(toStr.trim(), 10),
            parseFloat(distStr.trim())
        );
    }
    return graph;
}

// ==========================================
// 4. App State & UI Controller
// ==========================================

const BASE_WIDTH = 1000;
const BASE_HEIGHT = 700;
const NODE_RADIUS = 10;

let graph = null;
let trie = new Trie();
let bst = new BST();
const historyList = new MyLinkedList();
const undoStack = new MyStack();

let activeRoute = null;
let animatedVisited = [];
let visibleEdgesCount = Infinity;
let hoveredArea = null;
let currentDfsRoutes = [];

let animTimer = null;
let animVisitedIdx = 0;
let animEdgeIdx = 0;
let animPhaseEdges = false;

// DOM elements
const canvas = document.getElementById("map-canvas");
const ctx = canvas.getContext("2d");
const wrapper = document.getElementById("canvas-wrapper");
const tooltipEl = document.getElementById("map-tooltip");

const startInput = document.getElementById("start-input");
const endInput = document.getElementById("end-input");
const startSuggestions = document.getElementById("start-suggestions");
const endSuggestions = document.getElementById("end-suggestions");
const algoSelect = document.getElementById("algo-select");
const statusBar = document.getElementById("status-bar");

const resDistance = document.getElementById("res-distance");
const resStops = document.getElementById("res-stops");
const resVisited = document.getElementById("res-visited");
const resPath = document.getElementById("res-path");

const dfsSection = document.getElementById("dfs-section");
const dfsList = document.getElementById("dfs-routes-list");

const speedSlider = document.getElementById("speed-slider");
const speedValue = document.getElementById("speed-value");
const skipAnimCheck = document.getElementById("skip-animation");

const blockSelect1 = document.getElementById("block-area-1");
const blockSelect2 = document.getElementById("block-area-2");
const historyUl = document.getElementById("history-list");
const bstChipsEl = document.getElementById("bst-areas-list");

const modalOverlay = document.getElementById("modal-overlay");
const modalTitle = document.getElementById("modal-title");
const modalBody = document.getElementById("modal-body");

function setStatus(msg, type = "ok") {
    statusBar.textContent = msg;
    statusBar.className = `status-bar status-${type}`;
}

// ==========================================
// 5. Canvas Rendering
// ==========================================

function resizeCanvas() {
    const rect = wrapper.getBoundingClientRect();
    const dpr = window.devicePixelRatio || 1;
    canvas.width = Math.max(1, Math.floor(rect.width * dpr));
    canvas.height = Math.max(1, Math.floor(rect.height * dpr));
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    redrawMap();
}

function getCanvasSize() {
    const rect = wrapper.getBoundingClientRect();
    return { w: rect.width, h: rect.height };
}

function isAreaInActiveRoute(areaId) {
    if (!activeRoute || !activeRoute.found || visibleEdgesCount < 0) return false;
    const maxNodes = Math.min(activeRoute.path.length, visibleEdgesCount + 1);
    for (let i = 0; i < maxNodes; i++) {
        if (activeRoute.path[i].id === areaId) return true;
    }
    return false;
}

function isRoadInActiveRoute(road) {
    if (!activeRoute || !activeRoute.found || activeRoute.path.length < 2) return false;
    const maxEdges = Math.min(activeRoute.path.length - 1, visibleEdgesCount);
    for (let i = 0; i < maxEdges; i++) {
        const p1 = activeRoute.path[i].id;
        const p2 = activeRoute.path[i + 1].id;
        if ((p1 === road.from.id && p2 === road.to.id) || (p1 === road.to.id && p2 === road.from.id)) {
            return true;
        }
    }
    return false;
}

function redrawMap() {
    if (!graph) return;
    const { w, h } = getCanvasSize();
    if (w <= 0 || h <= 0) return;

    const scaleX = w / BASE_WIDTH;
    const scaleY = h / BASE_HEIGHT;

    // Background
    ctx.fillStyle = "#0e131d";
    ctx.fillRect(0, 0, w, h);

    // Grid lines
    ctx.strokeStyle = "#172030";
    ctx.lineWidth = 0.6;
    ctx.beginPath();
    for (let gx = 0; gx < w; gx += 50 * scaleX) {
        ctx.moveTo(gx, 0);
        ctx.lineTo(gx, h);
    }
    for (let gy = 0; gy < h; gy += 50 * scaleY) {
        ctx.moveTo(0, gy);
        ctx.lineTo(w, gy);
    }
    ctx.stroke();

    // 1. Roads
    for (const road of graph.allRoads) {
        const x1 = road.from.x * scaleX;
        const y1 = road.from.y * scaleY;
        const x2 = road.to.x * scaleX;
        const y2 = road.to.y * scaleY;
        const inRoute = isRoadInActiveRoute(road);

        if (road.blocked) {
            ctx.save();
            ctx.strokeStyle = "rgba(255, 59, 48, 0.3)";
            ctx.lineWidth = 6;
            ctx.beginPath(); ctx.moveTo(x1, y1); ctx.lineTo(x2, y2); ctx.stroke();

            ctx.strokeStyle = "#ff3b30";
            ctx.lineWidth = 2.5;
            ctx.setLineDash([8, 6]);
            ctx.beginPath(); ctx.moveTo(x1, y1); ctx.lineTo(x2, y2); ctx.stroke();
            ctx.restore();
        } else if (inRoute) {
            ctx.strokeStyle = "rgba(255, 215, 0, 0.35)";
            ctx.lineWidth = 8;
            ctx.beginPath(); ctx.moveTo(x1, y1); ctx.lineTo(x2, y2); ctx.stroke();

            ctx.strokeStyle = "#ffd700";
            ctx.lineWidth = 4;
            ctx.beginPath(); ctx.moveTo(x1, y1); ctx.lineTo(x2, y2); ctx.stroke();
        } else {
            ctx.strokeStyle = "#223246";
            ctx.lineWidth = 1.8;
            ctx.beginPath(); ctx.moveTo(x1, y1); ctx.lineTo(x2, y2); ctx.stroke();
        }

        // Distance badge
        const mx = (x1 + x2) / 2;
        const my = (y1 + y2) / 2;
        ctx.fillStyle = "rgba(14, 19, 29, 0.85)";
        ctx.fillRect(mx - 10, my - 7, 20, 13);
        ctx.font = "10px 'Segoe UI', sans-serif";
        ctx.fillStyle = road.blocked ? "#ff8080" : (inRoute ? "#ffe082" : "#78909c");
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillText(String(road.distance), mx, my);
    }

    // 2. Areas
    const startId = activeRoute && activeRoute.found && activeRoute.path.length ? activeRoute.path[0].id : null;
    const endId = activeRoute && activeRoute.found && activeRoute.path.length ? activeRoute.path[activeRoute.path.length - 1].id : null;
    const visitedSet = new Set(animatedVisited.map(a => a.id));

    ctx.textAlign = "left";
    ctx.textBaseline = "middle";

    for (const area of graph.allAreas) {
        const cx = area.x * scaleX;
        const cy = area.y * scaleY;
        const isHovered = hoveredArea && hoveredArea.id === area.id;
        const r = isHovered ? NODE_RADIUS + 4 : NODE_RADIUS;

        const isStart = area.id === startId;
        const isEnd = area.id === endId;
        const inRoute = isAreaInActiveRoute(area.id);
        const isVisited = visitedSet.has(area.id);

        let fill = "#263238";
        let halo = null;
        if (isStart) { fill = "#00e676"; halo = "rgba(0, 230, 118, 0.35)"; }
        else if (isEnd) { fill = "#ff9100"; halo = "rgba(255, 145, 0, 0.35)"; }
        else if (inRoute) { fill = "#ffd700"; halo = "rgba(255, 215, 0, 0.35)"; }
        else if (isVisited) { fill = "#00b0ff"; halo = "rgba(0, 229, 255, 0.35)"; }

        if (halo) {
            ctx.fillStyle = halo;
            ctx.beginPath();
            ctx.arc(cx, cy, r + 5, 0, Math.PI * 2);
            ctx.fill();
        }

        ctx.fillStyle = fill;
        ctx.beginPath();
        ctx.arc(cx, cy, r, 0, Math.PI * 2);
        ctx.fill();

        ctx.strokeStyle = isHovered ? "#ffffff" : (inRoute ? "#fff9c4" : "#546e7a");
        ctx.lineWidth = isHovered ? 2.5 : 1.5;
        ctx.stroke();

        ctx.font = `bold ${isHovered ? 12 : 11}px 'Segoe UI', sans-serif`;
        ctx.fillStyle = isHovered ? "#ffffff" : (inRoute ? "#ffd700" : (isVisited ? "#80d8ff" : "#cfd8dc"));
        ctx.fillText(area.name, cx + r + 5, cy);
    }

    // 3. Map Legend
    drawLegend(16, h - 126);
}

function drawLegend(x, y) {
    ctx.fillStyle = "rgba(20, 25, 35, 0.9)";
    ctx.strokeStyle = "#2c3e50";
    ctx.lineWidth = 1;
    ctx.beginPath();
    ctx.roundRect(x, y, 165, 112, 8);
    ctx.fill();
    ctx.stroke();

    ctx.textAlign = "left";
    ctx.textBaseline = "middle";
    ctx.font = "bold 10px 'Segoe UI', sans-serif";
    ctx.fillStyle = "#00e5ff";
    ctx.fillText("MAP LEGEND", x + 10, y + 14);

    const items = [
        { color: "#00e676", label: "Start Area", type: "dot", y: y + 32 },
        { color: "#ff9100", label: "Destination", type: "dot", y: y + 49 },
        { color: "#00b0ff", label: "Explored (Visited)", type: "dot", y: y + 66 },
        { color: "#ffd700", label: "Final Route", type: "line", y: y + 83 },
        { color: "#ff3b30", label: "Blocked Road", type: "dash", y: y + 100 }
    ];

    for (const item of items) {
        if (item.type === "dot") {
            ctx.fillStyle = item.color;
            ctx.beginPath();
            ctx.arc(x + 15, item.y, 4, 0, Math.PI * 2);
            ctx.fill();
        } else if (item.type === "line") {
            ctx.fillStyle = item.color;
            ctx.fillRect(x + 10, item.y - 2, 12, 4);
        } else {
            ctx.save();
            ctx.strokeStyle = item.color;
            ctx.lineWidth = 2;
            ctx.setLineDash([4, 3]);
            ctx.beginPath();
            ctx.moveTo(x + 10, item.y);
            ctx.lineTo(x + 22, item.y);
            ctx.stroke();
            ctx.restore();
        }
        ctx.font = "11px 'Segoe UI', sans-serif";
        ctx.fillStyle = "#cfd8dc";
        ctx.fillText(item.label, x + 28, item.y);
    }
}

// Hit testing
function findAreaAt(sx, sy) {
    const { w, h } = getCanvasSize();
    const scaleX = w / BASE_WIDTH;
    const scaleY = h / BASE_HEIGHT;
    const hitSq = (NODE_RADIUS + 7) ** 2;
    for (const area of graph.allAreas) {
        const dx = sx - area.x * scaleX;
        const dy = sy - area.y * scaleY;
        if (dx * dx + dy * dy <= hitSq) return area;
    }
    return null;
}

function pointToSegDist(px, py, x1, y1, x2, y2) {
    const dx = x2 - x1;
    const dy = y2 - y1;
    if (dx === 0 && dy === 0) return Math.hypot(px - x1, py - y1);
    let t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
    t = Math.max(0, Math.min(1, t));
    return Math.hypot(px - (x1 + t * dx), py - (y1 + t * dy));
}

function findRoadAt(sx, sy) {
    const { w, h } = getCanvasSize();
    const scaleX = w / BASE_WIDTH;
    const scaleY = h / BASE_HEIGHT;
    for (const road of graph.allRoads) {
        const d = pointToSegDist(sx, sy, road.from.x * scaleX, road.from.y * scaleY, road.to.x * scaleX, road.to.y * scaleY);
        if (d <= 8) return road;
    }
    return null;
}

// ==========================================
// 6. Animation & Search Handling
// ==========================================

function stopAnimation() {
    if (animTimer) {
        clearInterval(animTimer);
        animTimer = null;
    }
}

function startAnimation(result) {
    stopAnimation();
    activeRoute = result;
    animatedVisited = [];
    visibleEdgesCount = 0;
    animVisitedIdx = 0;
    animEdgeIdx = 0;
    animPhaseEdges = false;
    redrawMap();
    playAnimation();
}

function playAnimation() {
    if (!activeRoute || !activeRoute.found) return;
    stopAnimation();
    const delay = parseInt(speedSlider.value, 10);
    animTimer = setInterval(() => {
        if (!animPhaseEdges) {
            if (animVisitedIdx < activeRoute.visitedOrder.length) {
                animatedVisited.push(activeRoute.visitedOrder[animVisitedIdx++]);
                redrawMap();
            } else {
                animPhaseEdges = true;
                animEdgeIdx = 0;
            }
        } else {
            const totalEdges = Math.max(0, activeRoute.path.length - 1);
            if (animEdgeIdx <= totalEdges) {
                visibleEdgesCount = animEdgeIdx++;
                redrawMap();
            } else {
                visibleEdgesCount = Infinity;
                stopAnimation();
                redrawMap();
            }
        }
    }, delay);
}

function displayRouteDetails(result) {
    resDistance.textContent = `${result.totalDistance.toFixed(1)} km`;
    resStops.textContent = String(result.stops);
    resVisited.textContent = String(result.visitedOrder.length);
    resPath.textContent = formatRoutePath(result.path);
}

function clearRouteDetails() {
    resDistance.textContent = "-";
    resStops.textContent = "-";
    resVisited.textContent = "0";
    resPath.textContent = "No route available.";
}

function recordHistory(startName, endName, algoName, result) {
    const rec = {
        startName,
        endName,
        algorithm: algoName,
        distance: result.totalDistance,
        text: `[${algoName}] ${startName} -> ${endName} (${result.totalDistance.toFixed(1)} km)`
    };
    undoStack.push(rec);
    historyList.addFirst(rec);
    if (historyList.size() > 10) {
        historyList.remove(historyList.get(historyList.size() - 1));
    }
    renderHistory();
}

function renderHistory() {
    historyUl.innerHTML = "";
    const items = historyList.toArray();
    if (items.length === 0) {
        historyUl.innerHTML = '<li class="empty-item">No searches yet.</li>';
        return;
    }
    for (const rec of items) {
        const li = document.createElement("li");
        li.textContent = rec.text;
        li.title = "Click to fill Start & Destination";
        li.addEventListener("click", () => {
            startInput.value = rec.startName;
            endInput.value = rec.endName;
            findRoute();
        });
        historyUl.appendChild(li);
    }
}

function renderDfsRoutes(routes) {
    dfsList.innerHTML = "";
    routes.forEach((r, idx) => {
        const li = document.createElement("li");
        li.textContent = `${r.totalDistance.toFixed(1)} km | ${r.stops} stops | ${formatRoutePath(r.path)}`;
        if (idx === 0) li.classList.add("active");
        li.addEventListener("click", () => {
            for (const child of dfsList.children) child.classList.remove("active");
            li.classList.add("active");
            stopAnimation();
            activeRoute = r;
            animatedVisited = r.visitedOrder;
            visibleEdgesCount = Infinity;
            displayRouteDetails(r);
            redrawMap();
        });
        dfsList.appendChild(li);
    });
}

function findRoute() {
    stopAnimation();
    const sTxt = startInput.value.trim();
    const eTxt = endInput.value.trim();

    if (!sTxt || !eTxt) {
        setStatus("Please enter both Start and Destination areas.", "warn");
        return;
    }

    const startArea = graph.getAreaByName(sTxt);
    const endArea = graph.getAreaByName(eTxt);
    if (!startArea) {
        setStatus(`Area '${sTxt}' not found. Try picking from autocomplete.`, "error");
        return;
    }
    if (!endArea) {
        setStatus(`Area '${eTxt}' not found. Try picking from autocomplete.`, "error");
        return;
    }
    if (startArea.id === endArea.id) {
        setStatus("Start and destination cannot be the same area.", "warn");
        return;
    }

    const algo = algoSelect.value;
    dfsSection.classList.add("hidden");

    let result;
    let algoLabel;

    if (algo === "dijkstra") {
        result = runDijkstra(graph, startArea.id, endArea.id);
        algoLabel = "Dijkstra";
    } else if (algo === "bfs") {
        result = runBfs(graph, startArea.id, endArea.id);
        algoLabel = "BFS";
    } else {
        currentDfsRoutes = runDfsAllRoutes(graph, startArea.id, endArea.id);
        if (currentDfsRoutes.length === 0) {
            setStatus(`No routes found between ${startArea.name} and ${endArea.name} (roads may be blocked).`, "error");
            activeRoute = null;
            animatedVisited = [];
            clearRouteDetails();
            redrawMap();
            return;
        }
        dfsSection.classList.remove("hidden");
        renderDfsRoutes(currentDfsRoutes);
        result = currentDfsRoutes[0];
        algoLabel = "DFS";
    }

    if (!result.found) {
        setStatus(`No route found between ${startArea.name} and ${endArea.name} (roads may be blocked).`, "error");
        activeRoute = result;
        animatedVisited = result.visitedOrder;
        visibleEdgesCount = 0;
        clearRouteDetails();
        redrawMap();
        return;
    }

    displayRouteDetails(result);
    recordHistory(startArea.name, endArea.name, algoLabel, result);

    if (skipAnimCheck.checked) {
        activeRoute = result;
        animatedVisited = result.visitedOrder;
        visibleEdgesCount = Infinity;
        redrawMap();
        setStatus(`Route found with ${algoLabel}! (Instant mode)`, "ok");
    } else {
        setStatus(`Route found with ${algoLabel}! Animating exploration...`, "ok");
        startAnimation(result);
    }
}

// ==========================================
// 7. Modals (Compare & Benchmark)
// ==========================================

function openModal(title, htmlContent) {
    modalTitle.textContent = title;
    modalBody.innerHTML = htmlContent;
    modalOverlay.classList.remove("hidden");
}

function showCompareModal() {
    const sArea = graph.getAreaByName(startInput.value.trim());
    const eArea = graph.getAreaByName(endInput.value.trim());
    if (!sArea || !eArea || sArea.id === eArea.id) {
        setStatus("Enter valid Start and Destination areas first to compare.", "warn");
        return;
    }

    const dij = runDijkstra(graph, sArea.id, eArea.id);
    const bfs = runBfs(graph, sArea.id, eArea.id);

    if (!dij.found || !bfs.found) {
        setStatus("No path available between these areas right now.", "error");
        return;
    }

    const dijDistWin = dij.totalDistance <= bfs.totalDistance;
    const bfsStopWin = bfs.stops <= dij.stops;
    const dijExpWin = dij.visitedOrder.length <= bfs.visitedOrder.length;

    const html = `
        <p style="margin-bottom:12px;color:#cfd8dc;">Route: <strong>${sArea.name}</strong> &rarr; <strong>${eArea.name}</strong></p>
        <table class="compare-table">
            <thead>
                <tr>
                    <th>Metric</th>
                    <th style="color:#ffd700;">Dijkstra (Shortest km)</th>
                    <th style="color:#00e676;">BFS (Fewest Stops)</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td>Total Distance</td>
                    <td class="${dijDistWin ? "winner" : ""}">${dij.totalDistance.toFixed(1)} km</td>
                    <td class="${!dijDistWin ? "winner" : ""}">${bfs.totalDistance.toFixed(1)} km</td>
                </tr>
                <tr>
                    <td>Number of Stops</td>
                    <td class="${!bfsStopWin ? "winner" : ""}">${dij.stops}</td>
                    <td class="${bfsStopWin ? "winner" : ""}">${bfs.stops}</td>
                </tr>
                <tr>
                    <td>Areas Explored</td>
                    <td class="${dijExpWin ? "winner" : ""}">${dij.visitedOrder.length}</td>
                    <td class="${!dijExpWin ? "winner" : ""}">${bfs.visitedOrder.length}</td>
                </tr>
            </tbody>
        </table>
        <p class="hint-text">
            &bull; <strong>Dijkstra</strong> uses a <code>MinHeap</code> to guarantee the lowest total distance.<br>
            &bull; <strong>BFS</strong> uses a FIFO <code>MyQueue</code> to guarantee the fewest intersection stops.<br>
            &bull; Green values highlight the optimal winner for each metric.
        </p>
    `;
    openModal("Comparison: Dijkstra vs BFS", html);
}

function showBenchmarkModal() {
    const iterations = 100000;
    const areasArr = graph.allAreas;
    const targets = ["Saddar", "Clifton", "Gulshan-e-Iqbal", "Surjani Town", "Landhi", "Kemari", "Model Colony", "FB Area"];

    // Warmup
    for (let i = 0; i < 5000; i++) {
        const t = targets[i % targets.length];
        graph.getAreaByName(t);
        bst.search(t);
    }

    const t0 = performance.now();
    for (let i = 0; i < iterations; i++) {
        const t = targets[i % targets.length].toLowerCase();
        for (let j = 0; j < areasArr.length; j++) {
            if (areasArr[j].name.toLowerCase() === t) break;
        }
    }
    const linearMs = performance.now() - t0;

    const t1 = performance.now();
    for (let i = 0; i < iterations; i++) {
        bst.search(targets[i % targets.length]);
    }
    const bstMs = performance.now() - t1;

    const t2 = performance.now();
    for (let i = 0; i < iterations; i++) {
        graph.getAreaByName(targets[i % targets.length]);
    }
    const hashMs = performance.now() - t2;

    const minTime = Math.min(linearMs, bstMs, hashMs);

    const html = `
        <p style="margin-bottom:12px;color:#cfd8dc;">Time taken for <strong>${iterations.toLocaleString()}</strong> area name lookups in your browser:</p>
        <table class="compare-table">
            <thead>
                <tr>
                    <th>Data Structure</th>
                    <th>Time (ms)</th>
                    <th>Complexity</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td>Array Linear Scan</td>
                    <td class="${linearMs === minTime ? "winner" : ""}">${linearMs.toFixed(2)} ms</td>
                    <td>O(N)</td>
                </tr>
                <tr>
                    <td>Binary Search Tree (BST)</td>
                    <td class="${bstMs === minTime ? "winner" : ""}">${bstMs.toFixed(2)} ms</td>
                    <td>O(log N)</td>
                </tr>
                <tr>
                    <td>Hash Table (Chaining)</td>
                    <td class="${hashMs === minTime ? "winner" : ""}">${hashMs.toFixed(2)} ms</td>
                    <td>O(1) average</td>
                </tr>
            </tbody>
        </table>
        <p class="hint-text">
            &bull; <strong>Hash Table</strong> maps keys straight to a bucket index in O(1) average time.<br>
            &bull; <strong>BST</strong> halves the search space on each comparison in O(log N) time.<br>
            &bull; <strong>Linear Scan</strong> inspects elements sequentially until found in O(N) time.
        </p>
    `;
    openModal("Lookup Performance Benchmark", html);
}

// ==========================================
// 8. Autocomplete & Event Wiring
// ==========================================

function wireAutocomplete(inputEl, dropdownEl) {
    inputEl.addEventListener("input", () => {
        const val = inputEl.value.trim();
        dropdownEl.innerHTML = "";
        if (!val) {
            dropdownEl.classList.add("hidden");
            return;
        }
        const matches = trie.getWordsWithPrefix(val);
        if (matches.length === 0 || (matches.length === 1 && matches[0].toLowerCase() === val.toLowerCase())) {
            dropdownEl.classList.add("hidden");
            return;
        }
        for (const match of matches.slice(0, 8)) {
            const div = document.createElement("div");
            div.className = "suggestion-item";
            div.textContent = match;
            div.addEventListener("mousedown", (e) => {
                e.preventDefault();
                inputEl.value = match;
                dropdownEl.classList.add("hidden");
            });
            dropdownEl.appendChild(div);
        }
        dropdownEl.classList.remove("hidden");
    });

    inputEl.addEventListener("blur", () => {
        setTimeout(() => dropdownEl.classList.add("hidden"), 150);
    });
}

function wireCanvasInteractions() {
    canvas.addEventListener("click", (e) => {
        const rect = canvas.getBoundingClientRect();
        const x = e.clientX - rect.left;
        const y = e.clientY - rect.top;

        const area = findAreaAt(x, y);
        if (area) {
            if (!startInput.value.trim()) {
                startInput.value = area.name;
                setStatus(`Selected ${area.name} as Start.`, "ok");
            } else if (!endInput.value.trim()) {
                endInput.value = area.name;
                setStatus(`Selected ${area.name} as Destination.`, "ok");
            } else {
                startInput.value = area.name;
                setStatus(`Updated Start to ${area.name}.`, "ok");
            }
            return;
        }

        const road = findRoadAt(x, y);
        if (road) {
            const nextState = !road.blocked;
            graph.setRoadBlocked(road.from.id, road.to.id, nextState);
            setStatus(`${nextState ? "Blocked" : "Unblocked"} road: ${road.from.name} <-> ${road.to.name}`, nextState ? "warn" : "ok");
            redrawMap();
            if (startInput.value.trim() && endInput.value.trim()) {
                findRoute();
            }
        }
    });

    canvas.addEventListener("mousemove", (e) => {
        const rect = canvas.getBoundingClientRect();
        const x = e.clientX - rect.left;
        const y = e.clientY - rect.top;
        const area = findAreaAt(x, y);
        if (area) {
            hoveredArea = area;
            const deg = graph.getNeighbors(area.id).length;
            tooltipEl.textContent = `${area.name}\nConnected roads: ${deg}`;
            tooltipEl.style.left = `${Math.min(rect.width - 150, x + 14)}px`;
            tooltipEl.style.top = `${Math.max(8, y - 10)}px`;
            tooltipEl.classList.remove("hidden");
            canvas.style.cursor = "pointer";
        } else {
            hoveredArea = null;
            tooltipEl.classList.add("hidden");
            canvas.style.cursor = findRoadAt(x, y) ? "pointer" : "crosshair";
        }
        redrawMap();
    });

    canvas.addEventListener("mouseleave", () => {
        hoveredArea = null;
        tooltipEl.classList.add("hidden");
        redrawMap();
    });
}

async function initApp() {
    const areasTxt = await loadTextOrFallback(["./data/areas.txt", "../data/areas.txt"], FALLBACK_AREAS_TXT);
    const roadsTxt = await loadTextOrFallback(["./data/roads.txt", "../data/roads.txt"], FALLBACK_ROADS_TXT);

    graph = buildGraphFromText(areasTxt, roadsTxt);
    trie = new Trie();
    bst = new BST();

    for (const area of graph.allAreas) {
        trie.insert(area.name);
        bst.insert(area.name, area);
    }

    // Populate dropdowns & BST chips
    const sortedAreas = bst.inorderTraversal();
    for (const a of sortedAreas) {
        const opt1 = new Option(a.name, a.name);
        const opt2 = new Option(a.name, a.name);
        blockSelect1.add(opt1);
        blockSelect2.add(opt2);

        const chip = document.createElement("button");
        chip.className = "area-chip";
        chip.textContent = a.name;
        chip.addEventListener("click", () => {
            if (!startInput.value.trim()) startInput.value = a.name;
            else endInput.value = a.name;
        });
        bstChipsEl.appendChild(chip);
    }

    wireAutocomplete(startInput, startSuggestions);
    wireAutocomplete(endInput, endSuggestions);
    wireCanvasInteractions();

    // Button listeners
    document.getElementById("btn-find-route").addEventListener("click", findRoute);
    document.getElementById("btn-compare").addEventListener("click", showCompareModal);
    document.getElementById("btn-benchmark").addEventListener("click", showBenchmarkModal);

    document.getElementById("btn-swap").addEventListener("click", () => {
        const tmp = startInput.value;
        startInput.value = endInput.value;
        endInput.value = tmp;
    });

    document.getElementById("btn-sample-route").addEventListener("click", () => {
        startInput.value = "Saddar";
        endInput.value = "Gulshan-e-Iqbal";
        algoSelect.value = "dijkstra";
        findRoute();
    });

    document.getElementById("btn-reset-roads").addEventListener("click", () => {
        graph.unblockAllRoads();
        setStatus("All roads unblocked.", "ok");
        redrawMap();
        if (startInput.value.trim() && endInput.value.trim()) findRoute();
    });

    document.getElementById("btn-play").addEventListener("click", playAnimation);
    document.getElementById("btn-pause").addEventListener("click", stopAnimation);
    document.getElementById("btn-reset-anim").addEventListener("click", () => {
        if (activeRoute && activeRoute.found) startAnimation(activeRoute);
    });

    speedSlider.addEventListener("input", () => {
        speedValue.textContent = `${speedSlider.value} ms`;
        if (animTimer) playAnimation();
    });

    document.getElementById("btn-sort-dist").addEventListener("click", () => {
        if (!currentDfsRoutes.length) return;
        currentDfsRoutes = mergeSortRoutes(currentDfsRoutes, "distance");
        renderDfsRoutes(currentDfsRoutes);
    });

    document.getElementById("btn-sort-stops").addEventListener("click", () => {
        if (!currentDfsRoutes.length) return;
        currentDfsRoutes = mergeSortRoutes(currentDfsRoutes, "stops");
        renderDfsRoutes(currentDfsRoutes);
    });

    document.getElementById("btn-block-road").addEventListener("click", () => toggleDropdownRoad(true));
    document.getElementById("btn-unblock-road").addEventListener("click", () => toggleDropdownRoad(false));

    document.getElementById("btn-undo").addEventListener("click", () => {
        if (undoStack.isEmpty()) {
            setStatus("No search to undo.", "warn");
            return;
        }
        const undone = undoStack.pop();
        historyList.remove(undone);
        renderHistory();
        setStatus(`Undone: ${undone.text}`, "ok");
    });

    document.getElementById("modal-close").addEventListener("click", () => modalOverlay.classList.add("hidden"));
    modalOverlay.addEventListener("click", (e) => {
        if (e.target === modalOverlay) modalOverlay.classList.add("hidden");
    });

    window.addEventListener("resize", resizeCanvas);
    resizeCanvas();
}

function toggleDropdownRoad(block) {
    const a1 = graph.getAreaByName(blockSelect1.value);
    const a2 = graph.getAreaByName(blockSelect2.value);
    if (!a1 || !a2) return;
    const ok = graph.setRoadBlocked(a1.id, a2.id, block);
    if (ok) {
        setStatus(`${block ? "Blocked" : "Unblocked"} road between ${a1.name} and ${a2.name}.`, block ? "warn" : "ok");
        redrawMap();
        if (startInput.value.trim() && endInput.value.trim()) findRoute();
    } else {
        setStatus(`No direct road connects ${a1.name} and ${a2.name}.`, "warn");
    }
}

initApp();
