import { useState } from "react";

export default function CreateTaskForm() {
    const [title, setTitle] = useState("");
    const [description, setDescription] = useState("");

    const handleSubmit = async (e) => {
        e.preventDefault();
        const response = await fetch("http://localhost:8080/api/tasks", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ title, description, type: "TODO", taskDate: new Date().toISOString().slice(0, 10) })
        });
        const data = await response.json();
        console.log("Created task:", data);
    };

    return (
        <form onSubmit={handleSubmit}>
            <input value={title} onChange={e => setTitle(e.target.value)} placeholder="Title" required />
            <input value={description} onChange={e => setDescription(e.target.value)} placeholder="Description" />
            <button type="submit">Create Task</button>
        </form>
    );
}
