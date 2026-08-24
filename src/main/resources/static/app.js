document.addEventListener('DOMContentLoaded', () => {
    // Navigation Tabs
    const navItems = document.querySelectorAll('.nav-item');
    const tabContents = document.querySelectorAll('.tab-content');

    navItems.forEach(item => {
        item.addEventListener('click', () => {
            const targetTab = item.getAttribute('data-tab');

            navItems.forEach(i => i.classList.remove('active'));
            tabContents.forEach(c => c.classList.remove('active'));

            item.classList.add('active');
            document.getElementById(`tab-${targetTab}`).classList.add('active');

            if (targetTab === 'exceptions') loadExceptionsList();
            if (targetTab === 'evaluation') loadEvaluationMetrics();
        });
    });

    // Buttons
    document.getElementById('btn-run').addEventListener('click', runPipeline);
    document.getElementById('btn-seed').addEventListener('click', seedDataset);
    document.getElementById('btn-qa-submit').addEventListener('click', submitQaQuery);

    document.querySelectorAll('.chip-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const query = btn.getAttribute('data-query');
            document.getElementById('qa-input').value = query;
            submitQaQuery();
        });
    });

    // Initial Load
    fetchSummary();
});

async function fetchSummary() {
    try {
        const res = await fetch('/report/summary');
        if (!res.ok) return;
        const data = await res.json();

        document.getElementById('metric-total').textContent = data.totalRecords || 0;
        document.getElementById('metric-matched').textContent = data.matched || 0;
        document.getElementById('metric-ai-resolved').textContent = data.aiResolved || 0;
        document.getElementById('metric-exceptions').textContent = data.exceptions || 0;
        document.getElementById('metric-rate').textContent = (data.matchRatePercent || 0) + '%';
    } catch (err) {
        console.error("Failed to fetch summary:", err);
    }
}

async function runPipeline() {
    const btn = document.getElementById('btn-run');
    btn.disabled = true;
    btn.innerHTML = '<span class="btn-icon">⏳</span> Running...';

    try {
        const res = await fetch('/reconcile/run', { method: 'POST' });
        const data = await res.json();
        await fetchSummary();
        alert(`Pipeline completed successfully!\nTotal: ${data.totalRecords}, Matched: ${data.matched}, AI Resolved: ${data.aiResolved}, Exceptions: ${data.exceptions}`);
    } catch (err) {
        alert("Pipeline run failed: " + err.message);
    } finally {
        btn.disabled = false;
        btn.innerHTML = '<span class="btn-icon">🚀</span> Run Reconciliation Pipeline';
    }
}

async function seedDataset() {
    const btn = document.getElementById('btn-seed');
    btn.disabled = true;
    btn.innerHTML = '<span class="btn-icon">⏳</span> Seeding...';

    try {
        const res = await fetch('/reconcile/seed', { method: 'POST' });
        const data = await res.json();
        await fetchSummary();
        alert(`Synthetic dataset (60+ records) seeded and reconciled successfully!\nMatch Rate: ${data.matchRatePercent}%`);
    } catch (err) {
        alert("Seeding failed: " + err.message);
    } finally {
        btn.disabled = false;
        btn.innerHTML = '<span class="btn-icon">🌱</span> Seed Synthetic Batch (60+ Records)';
    }
}

async function loadExceptionsList() {
    const tbody = document.getElementById('exceptions-tbody');
    tbody.innerHTML = '<tr><td colspan="5" class="empty-state">Loading exceptions...</td></tr>';

    try {
        const res = await fetch('/report/exceptions');
        const exceptions = await res.json();

        if (!exceptions || exceptions.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-state">No exceptions found in current batch.</td></tr>';
            return;
        }

        tbody.innerHTML = '';
        exceptions.forEach(ex => {
            const tr = document.createElement('tr');
            const statusTag = ex.resolved ? '<span class="tag resolved">AI RESOLVED</span>' : '<span class="tag unresolved">UNRESOLVED</span>';

            tr.innerHTML = `
                <td><strong>${ex.exceptionCode}</strong></td>
                <td>${ex.settlementId || '--'}</td>
                <td><span class="badge-type">${ex.possibleCause}</span></td>
                <td>₹${ex.amount ? ex.amount.toFixed(2) : '0.00'}</td>
                <td>${statusTag}</td>
            `;

            tr.addEventListener('click', () => {
                document.querySelectorAll('#exceptions-tbody tr').forEach(r => r.classList.remove('selected'));
                tr.classList.add('selected');
                loadExceptionDetail(ex.exceptionCode);
            });

            tbody.appendChild(tr);
        });

        // Select first automatically
        if (exceptions.length > 0) {
            tbody.children[0].click();
        }
    } catch (err) {
        tbody.innerHTML = '<tr><td colspan="5" class="empty-state">Error loading exceptions.</td></tr>';
    }
}

async function loadExceptionDetail(code) {
    const detailContainer = document.getElementById('exception-detail-content');
    detailContainer.innerHTML = '<div>Loading detail and audit log...</div>';

    try {
        const [detailRes, auditRes] = await Promise.all([
            fetch(`/report/exceptions/${code}`),
            fetch(`/report/exceptions/${code}/audit`)
        ]);

        const detail = await detailRes.json();
        const audit = await auditRes.json();

        let candidatesHtml = '<div style="color:var(--text-muted)">No candidate ledger records shortlisted</div>';
        if (detail.candidates && detail.candidates.length > 0) {
            candidatesHtml = detail.candidates.map(c => 
                `<div style="padding:6px 10px; background:rgba(255,255,255,0.05); margin-top:4px; border-radius:6px;">
                    Order: <strong>${c.orderId}</strong> | Amount: ₹${c.amount ? c.amount.toFixed(2) : '0.00'}
                </div>`
            ).join('');
        }

        let auditHtml = audit.map(a => `
            <div class="timeline-item ${a.outcome}">
                <div class="timeline-header">
                    <span>${a.stage}</span>
                    <span>${a.outcome}</span>
                </div>
                <div class="timeline-detail">${a.detail || ''}</div>
            </div>
        `).join('');

        detailContainer.innerHTML = `
            <div style="margin-bottom:16px;">
                <h4 style="font-size:16px; margin-bottom:6px;">${detail.exceptionCode} — ${detail.settlementId}</h4>
                <div style="font-size:13px; color:var(--text-secondary)">Cause: <strong>${detail.possibleCause}</strong></div>
                <div style="font-size:13px; color:var(--text-secondary); margin-top:4px;">AI Confidence: <strong>${detail.aiConfidence ? (detail.aiConfidence * 100).toFixed(0) + '%' : 'N/A'}</strong></div>
            </div>

            <div style="margin-bottom:16px; padding:12px; background:rgba(14,165,233,0.1); border-left:3px solid var(--accent-blue); border-radius:6px;">
                <div style="font-size:12px; font-weight:700; color:var(--accent-blue); margin-bottom:4px;">REASONING EXPLANATION</div>
                <div style="font-size:13px;">${detail.explanation}</div>
            </div>

            <div style="margin-bottom:20px;">
                <div style="font-size:12px; font-weight:700; color:var(--text-secondary); margin-bottom:6px;">SHORTLISTED CANDIDATES (CAPPED TOP 2-3)</div>
                ${candidatesHtml}
            </div>

            <div>
                <div style="font-size:12px; font-weight:700; color:var(--text-secondary); margin-bottom:8px;">STAGE AUDIT TRAIL</div>
                <div class="timeline">${auditHtml}</div>
            </div>
        `;

    } catch (err) {
        detailContainer.innerHTML = '<div class="empty-detail">Failed to load exception detail.</div>';
    }
}

async function loadEvaluationMetrics() {
    try {
        const [accRes, benchRes] = await Promise.all([
            fetch('/evaluation/accuracy'),
            fetch('/evaluation/throughput')
        ]);

        const acc = await accRes.json();
        const bench = await benchRes.json();

        document.getElementById('eval-det-acc').textContent = (acc.deterministicAccuracy * 100).toFixed(1) + '%';
        document.getElementById('eval-ai-acc').textContent = (acc.aiResolutionAccuracy * 100).toFixed(1) + '%';
        document.getElementById('eval-class-acc').textContent = (acc.exceptionClassificationAccuracy * 100).toFixed(1) + '%';
        document.getElementById('eval-precision').textContent = (acc.overallPrecision * 100).toFixed(1) + '%';
        document.getElementById('eval-recall').textContent = (acc.overallRecall * 100).toFixed(1) + '%';

        document.getElementById('bench-records').textContent = bench.recordsProcessed;
        document.getElementById('bench-time').textContent = bench.totalTimeSeconds + ' sec';
        document.getElementById('bench-throughput').textContent = bench.throughputPerSecond + ' records/sec';
        document.getElementById('bench-llm-count').textContent = bench.llmCallCount;
        document.getElementById('bench-llm-percent').textContent = bench.llmCallPercent + '%';
        document.getElementById('bench-llm-latency').textContent = bench.averageLlmLatencyMs + ' ms';
    } catch (err) {
        console.error("Failed to load evaluation metrics:", err);
    }
}

async function submitQaQuery() {
    const input = document.getElementById('qa-input');
    const query = input.value.trim();
    if (!query) return;

    const resultBox = document.getElementById('qa-result-box');
    resultBox.classList.remove('hidden');
    resultBox.innerHTML = '<div>Querying stored reconciliation audit data...</div>';

    try {
        const res = await fetch(`/qa?question=${encodeURIComponent(query)}`);
        const data = await res.json();

        let auditLogs = '';
        if (data.auditTrail && data.auditTrail.length > 0) {
            auditLogs = data.auditTrail.map(a => `
                <div style="font-size:12px; margin-top:4px; color:var(--text-secondary)">
                    • [${a.stage}] <strong>${a.outcome}</strong>: ${a.detail}
                </div>
            `).join('');
        }

        resultBox.innerHTML = `
            <div style="font-weight:700; color:var(--accent-blue); margin-bottom:6px;">Result for "${data.recordId || 'Query'}":</div>
            <div style="font-size:14px; margin-bottom:12px; line-height:1.6;">${data.answer}</div>
            ${auditLogs ? `<div style="margin-top:12px; border-top:1px solid var(--border-color); padding-top:8px;">
                <div style="font-size:12px; font-weight:700; color:var(--text-muted)">STORED AUDIT TRAIL LOGS:</div>
                ${auditLogs}
            </div>` : ''}
        `;
    } catch (err) {
        resultBox.innerHTML = '<div style="color:var(--accent-orange)">Failed to retrieve answer.</div>';
    }
}
