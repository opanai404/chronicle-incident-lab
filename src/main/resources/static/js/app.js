const state = {
    incidents: [],
    selectedId: null
};

const elements = {
    healthStatus: document.querySelector("#healthStatus"),
    incidentCount: document.querySelector("#incidentCount"),
    incidentList: document.querySelector("#incidentList"),
    incidentId: document.querySelector("#incidentId"),
    incidentTitle: document.querySelector("#incidentTitle"),
    serviceRow: document.querySelector("#serviceRow"),
    postmortemLink: document.querySelector("#postmortemLink"),
    executiveSummary: document.querySelector("#executiveSummary"),
    confidenceToken: document.querySelector("#confidenceToken"),
    causeList: document.querySelector("#causeList"),
    actionList: document.querySelector("#actionList"),
    severityValue: document.querySelector("#severityValue"),
    statusValue: document.querySelector("#statusValue"),
    durationValue: document.querySelector("#durationValue"),
    eventValue: document.querySelector("#eventValue"),
    timeline: document.querySelector("#timeline"),
    evidencePane: document.querySelector("#evidencePane")
};

async function init() {
    await Promise.all([loadHealth(), loadIncidents()]);
}

async function loadHealth() {
    try {
        const health = await fetchJson("/api/health");
        elements.healthStatus.textContent = `${health.status} / ${health.incidentCount} incidents`;
    } catch (error) {
        elements.healthStatus.textContent = "Health unavailable";
    }
}

async function loadIncidents() {
    state.incidents = await fetchJson("/api/incidents");
    elements.incidentCount.textContent = state.incidents.length;
    renderIncidentList();
    if (state.incidents.length > 0) {
        await selectIncident(state.incidents[0].id);
    }
}

function renderIncidentList() {
    elements.incidentList.replaceChildren();
    for (const incident of state.incidents) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "incident-button";
        button.dataset.incidentId = incident.id;
        button.addEventListener("click", () => selectIncident(incident.id));

        const title = document.createElement("strong");
        title.textContent = incident.title;

        const meta = document.createElement("div");
        meta.className = "incident-meta";
        meta.append(
                severityToken(incident.severity),
                textSpan(`${incident.eventCount} events`)
        );

        button.append(title, meta);
        elements.incidentList.append(button);
    }
}

async function selectIncident(incidentId) {
    state.selectedId = incidentId;
    for (const button of elements.incidentList.querySelectorAll(".incident-button")) {
        button.classList.toggle("active", button.dataset.incidentId === incidentId);
    }

    const [incident, summary] = await Promise.all([
        fetchJson(`/api/incidents/${incidentId}`),
        fetchJson(`/api/incidents/${incidentId}/summary`)
    ]);

    renderIncident(incident, summary);
}

function renderIncident(incident, summary) {
    elements.incidentId.textContent = incident.id;
    elements.incidentTitle.textContent = incident.title;
    elements.postmortemLink.href = `/api/incidents/${incident.id}/postmortem.md`;
    elements.postmortemLink.setAttribute("download", `${incident.id.toLowerCase()}-postmortem.md`);

    elements.serviceRow.replaceChildren(...incident.impactedServices.map(service => {
        const chip = document.createElement("span");
        chip.className = "service-chip";
        chip.textContent = service;
        return chip;
    }));

    elements.executiveSummary.textContent = summary.executiveSummary;
    elements.confidenceToken.textContent = `${summary.confidence} confidence`;
    renderList(elements.causeList, summary.probableCauses);
    renderList(elements.actionList, summary.recommendedActions);

    elements.severityValue.replaceChildren(severityToken(summary.severity));
    elements.statusValue.textContent = summary.status;
    elements.durationValue.textContent = summary.duration;
    elements.eventValue.textContent = summary.eventCount;

    renderTimeline(incident.events);
    renderEvidence(incident.events);
}

function renderTimeline(events) {
    elements.timeline.replaceChildren();
    for (const event of events) {
        const item = document.createElement("article");
        item.className = `timeline-item ${severityClass(event.severity)}`;

        const time = document.createElement("time");
        time.className = "event-time";
        time.dateTime = event.timestamp;
        time.textContent = formatTime(event.timestamp);

        const copy = document.createElement("div");
        copy.className = "event-copy";
        const title = document.createElement("strong");
        title.textContent = `${event.type.replaceAll("_", " ")} / ${event.service}`;
        const detail = document.createElement("p");
        detail.textContent = `${event.title}. ${event.detail}`;
        copy.append(title, detail);

        item.append(time, copy);
        elements.timeline.append(item);
    }
}

function renderEvidence(events) {
    elements.evidencePane.replaceChildren();
    const evidenceEvents = events.filter(event => event.evidence.length > 0);
    for (const event of evidenceEvents) {
        const item = document.createElement("article");
        item.className = "evidence-item";
        const title = document.createElement("strong");
        title.textContent = event.title;
        item.append(title);
        for (const reference of event.evidence) {
            const code = document.createElement("code");
            code.textContent = reference;
            item.append(code);
        }
        elements.evidencePane.append(item);
    }
}

function renderList(target, values) {
    target.replaceChildren();
    for (const value of values) {
        const item = document.createElement("li");
        item.textContent = value;
        target.append(item);
    }
}

function severityToken(severity) {
    const token = document.createElement("span");
    token.className = `severity-token ${severityClass(severity)}`;
    token.textContent = severity.toLowerCase();
    return token;
}

function severityClass(severity) {
    return `sev-${severity.toLowerCase()}`;
}

function textSpan(value) {
    const span = document.createElement("span");
    span.textContent = value;
    return span;
}

function formatTime(value) {
    return new Intl.DateTimeFormat(undefined, {
        dateStyle: "medium",
        timeStyle: "short",
        timeZone: "UTC"
    }).format(new Date(value));
}

async function fetchJson(url) {
    const response = await fetch(url, {headers: {"Accept": "application/json"}});
    if (!response.ok) {
        throw new Error(`${url} returned ${response.status}`);
    }
    return response.json();
}

init().catch(error => {
    elements.incidentTitle.textContent = "Unable to load incident workspace";
    elements.executiveSummary.textContent = error.message;
});
