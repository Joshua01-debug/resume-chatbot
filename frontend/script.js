async function analyze() {
    const file = document.getElementById("resumeFile").files[0];
    const jobDesc = document.getElementById("jobDesc").value.trim();

    if (!file) return alert("Please upload a PDF resume.");
    if (!jobDesc) return alert("Please enter a job description.");

    addMsg("You", "Resume uploaded. Job: " + jobDesc.slice(0, 50) + "...", "user");
    addMsg("Bot", "⏳ Analyzing... please wait.", "bot");

    const form = new FormData();
    form.append("resume", file);
    form.append("jobDescription", jobDesc);

    try {
        const res = await fetch("http://localhost:8080/api/analyze", {
            method: "POST", body: form
        });
        const data = await res.json();

        // Remove loading message
        document.querySelectorAll(".msg.bot:last-child")[0]?.remove();

        addMsg("Bot", data.analysis.replace(/\n/g, "<br>"), "bot");
    } catch (e) {
        addMsg("Bot", "❌ Error. Make sure the server is running.", "bot");
    }
}

function addMsg(who, text, cls) {
    const box = document.getElementById("chatbox");
    const d = document.createElement("div");
    d.className = "msg " + cls;
    d.innerHTML = `<b>${who}:</b> ${text}`;
    box.appendChild(d);
    box.scrollTop = box.scrollHeight;
}