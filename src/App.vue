<script setup lang="ts">
import {computed,shallowRef,onMounted,onUnmounted} from 'vue'
import {Desk,select,categories,stages,value,formatDate,type State} from './desk'
const desk=new Desk()
const s=shallowRef(desk.state)
const off=desk.subscribe(state=>{s.value=state})
let stop:(()=>void)|undefined
onMounted(()=>{stop=desk.start()})
onUnmounted(()=>{off();stop?.()})
const count=(state:State)=>Object.fromEntries(stages.map(stage=>[stage,state.records.filter(r=>r.stage===stage).length]))
const visible=computed(()=>select(s.value.records,s.value.query,s.value.filter,s.value.sort,s.value.stageFilter))
const totals=computed(()=>count(s.value))
</script>
<template>
<header class="top"><div class="wrap bar"><a class="brand" href="#board"><span class="mark" aria-hidden="true">◫</span>Invoice Rejection Replay</a><nav aria-label="Workspace"><a href="#board" :aria-current="s.page==='board' ? 'page' : undefined">Replays</a><a href="#guide" :aria-current="s.page==='guide' ? 'page' : undefined">Replay guide</a><a href="#evidence">Passed replays</a></nav></div></header>
<main class="wrap">
<template v-if="s.page==='board'">
<section class="hero"><div><p class="eyebrow">BILLING QUALITY / REJECTION REPLAY / WORK QUEUE</p><h1>Invoice Rejection Replay</h1><p class="lead">Replay a corrected sample invoice and track the checks that pass before closing the rejection.</p></div><button type="button" @click="desk.edit()">New rejection replay</button></section>
<section class="stats" aria-label="Queue by stage"><template v-for="stage in stages" :key="stage"><div class="stat"><span class="stat-label">{{ stage }}</span><strong>{{ totals[stage] ?? 0 }}</strong></div></template></section>
<section class="panel" aria-labelledby="queue"><div class="panel-head"><h2 id="queue">Rejection replay queue</h2><span>{{ visible.length }} visible</span></div>
<div class="filters"><label>Search records<input type="search" placeholder="Title, team or reference" :value="s.query" @input="desk.set({query:value($event)})" /></label><label>Rejection reason<select aria-label="Rejection reason" :value="s.filter" @change="desk.set({filter:value($event)})"><option value="">All settings</option><template v-for="x in categories" :key="x"><option :value="x">{{ x }}</option></template></select></label><label>Progress<select aria-label="Progress" :value="s.stageFilter" @change="desk.set({stageFilter:value($event)})"><option value="">All stages</option><option v-for="stage in stages" :key="stage" :value="stage">{{ stage }}</option></select></label><label>Sort by<select aria-label="Sort by" :value="s.sort" @change="desk.set({sort:value($event)})"><option value="due">Due date</option><option value="title">Title</option><option value="amount">Checks passed (high to low)</option><option value="attention">Needs attention first</option></select></label></div>
<template v-if="s.success"><p role="status" class="success">{{ s.success }}</p></template>
<template v-if="s.error"><p role="alert">{{ s.error }}</p><button type="button" @click="desk.load()">Reload list</button></template>
<template v-if="s.loading"><p role="status">Loading records…</p></template>
<template v-if="!s.loading && !s.error && visible.length===0"><p class="empty">No records match. Change the search or category.</p></template>
<ul class="records"><template v-for="row in visible" :key="row.id"><li><div><strong>{{ row.title }}</strong><small>{{ row.owner }} · {{ row.context }}</small><small class="measurement">Checks passed: {{ row.amount }} · Checks planned: {{row.target}}</small></div><span class="pill">{{ row.category }}</span><span>{{ row.stage }}</span><span>{{ formatDate(row.due) }}</span><button type="button" class="secondary" @click="desk.edit(row)" :aria-label="'Edit '+row.title">Edit</button></li></template></ul></section></template>
<template v-if="s.page==='editor'"><div class="inner"><a href="#board">← Back to replays</a><p class="eyebrow">BILLING QUALITY / REJECTION REPLAY / RECORD</p><h1>{{ s.id?'Edit record':'New record' }}</h1><form class="panel form" @submit="desk.save($event)">
<label>Rejection replay title<input required type="text" maxLength="100" :value="s.draft.title" @input="desk.field('title',$event)" /></label><label>Billing reviewer<input required type="text" maxLength="80" :value="s.draft.owner" @input="desk.field('owner',$event)" /></label><label>Rejection reason<select aria-label="Rejection reason" :value="s.draft.category" @change="desk.field('category',$event)"><template v-for="x in categories" :key="x"><option :value="x">{{ x }}</option></template></select></label><label>Stage<select aria-label="Stage" :value="s.draft.stage" @change="desk.field('stage',$event)"><template v-for="x in stages" :key="x"><option :value="x">{{ x }}</option></template></select></label><label>Replay reference<input required type="text" maxLength="100" :value="s.draft.context" @input="desk.field('context',$event)" /></label><label>Checks passed<input type="number" required min="0" max="30" step="1"  :value="s.draft.amount ?? ''" @input="desk.field('amount',$event)" /></label><label>Checks planned<input type="number" required min="1" max="30" step="1" :value="s.draft.target ?? ''" @input="desk.field('target',$event)" /></label><label>Due date<input required type="date"  :value="s.draft.due" @input="desk.field('due',$event)" /></label>
<label class="wide">Rejection replay evidence and next step<textarea required maxLength="500" rows="3" :value="s.draft.notes" @input="desk.field('notes',$event)"></textarea></label><p class="wide help">Every planned check must pass before closing the replay.</p>
<template v-if="s.error"><p role="alert" class="wide">{{ s.error }}</p></template>
<div class="wide form-actions"><button type="submit" :disabled="s.saving">{{ s.saving?'Saving…':'Save record' }}</button><a href="#board">Cancel</a></div></form></div></template>
<template v-if="s.page==='guide'"><div class="inner"><p class="eyebrow">BILLING QUALITY / REJECTION REPLAY / PLAYBOOK</p><h1>Reproduce the rejection with sample data</h1><article class="panel guide"><h2>Review checklist</h2><p>Record the reason from the rejection response. Recreate it with a fictional document, then use the agreed checks to compare the original and corrected samples.</p><h2>Before closing a record</h2><p>Close the replay when every planned check passes and the notes describe what changed. This tool does not send invoices or give tax advice.</p><a href="https://einvoice.belgium.be/en/FAQ/specific-questions-about-e-invoicing">Read the official background</a></article></div></template>
<template v-if="s.page==='evidence'">
<div class="inner"><p class="eyebrow">BILLING QUALITY / REJECTION REPLAY / COMPLETED WORK</p><h1>Passed replays</h1>
<p class="lead">Review completed records and download the supporting notes.</p>
<button type="button" class="export" @click="desk.downloadEvidence()" :disabled="!totals[stages[2]]">Download evidence CSV</button>
<div class="evidence-grid">
<template v-if="s.loading"><p role="status">Loading evidence…</p></template>
<template v-if="s.error"><p role="alert">Evidence could not load. Return to the queue and reload the list.</p></template>
<template v-if="!s.loading && !s.error && !visible.some(row=>row.stage===stages[2])"><p>No closed records to show yet.</p></template>
<article class="panel" v-for="row in visible.filter(r=>r.stage===stages[2])" :key="row.id"><h2>{{row.title}}</h2><small>{{row.owner}} · {{row.context}}</small><p>{{row.notes}}</p><button class="secondary" @click="desk.edit(row)">Review record</button></article>
</div><p><a href="#board">Back to replays</a></p></div></template>
</main><footer class="wrap footer">Invoice Rejection Replay <span>·</span> Sample workspace</footer></template>
