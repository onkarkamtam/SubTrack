<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>SubTrack | Dashboard</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="app-shell">
    <aside class="sidebar">
        <a class="brand" href="/">SubTrack<span>.</span></a>
        <div class="side-label">WORKSPACE</div>
        <a class="side-link selected" href="/">▦ &nbsp; Overview</a>
        <a class="side-link" href="/subscriptions/new">＋ &nbsp; Add subscription</a>
        <div class="side-note">
            <div class="note-icon">↗</div>
            <strong>Stay in control</strong>
            <p>Keep an eye on renewals and recurring expenses.</p>
        </div>
        <%@ include file="/WEB-INF/jsp/fragments/user-box.jspf" %>
        <div class="side-footer">SUBTRACK · STUDENT PROJECT</div>
    </aside>

    <main class="main-content">
        <header class="topbar">
            <div><span class="breadcrumb">Workspace /</span> <strong>Overview</strong></div>
            <a class="button primary" href="/subscriptions/new">＋ Add subscription</a>
        </header>

        <section class="page-heading">
            <div>
                <p class="eyebrow">SUBSCRIPTION CONTROL CENTER</p>
                <h1>Good overview.</h1>
                <p class="muted">Manage recurring services and understand where your money goes.</p>
            </div>
            <div class="date-chip">● &nbsp; Live dashboard</div>
        </section>

        <c:if test="${not empty message}">
            <div class="alert"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <section class="stats-grid">
            <article class="stat-card">
                <div class="stat-top"><span>Total subscriptions</span><span class="stat-icon violet">▤</span></div>
                <strong><c:out value="${totalCount}"/></strong>
                <small>All saved plans</small>
            </article>
            <article class="stat-card">
                <div class="stat-top"><span>Active plans</span><span class="stat-icon green">✓</span></div>
                <strong><c:out value="${activeCount}"/></strong>
                <small>Currently active</small>
            </article>
            <article class="stat-card">
                <div class="stat-top"><span>Monthly spending</span><span class="stat-icon orange">$</span></div>
                <strong>$ <fmt:formatNumber value="${monthlyTotal}" minFractionDigits="2" maxFractionDigits="2"/></strong>
                <small>Estimated monthly equivalent</small>
            </article>
            <article class="stat-card">
                <div class="stat-top"><span>Yearly projection</span><span class="stat-icon blue">↗</span></div>
                <strong>$ <fmt:formatNumber value="${yearlyTotal}" minFractionDigits="2" maxFractionDigits="2"/></strong>
                <small>Estimated annual spending</small>
            </article>
        </section>

        <section class="content-grid">
            <article class="panel">
                <div class="panel-heading">
                    <div><h2>Spending by category</h2><p class="muted">Monthly equivalent of active subscriptions</p></div>
                </div>
                <c:choose>
                    <c:when test="${empty categorySpend}">
                        <div class="empty-inline">Add subscriptions to see your spending breakdown.</div>
                    </c:when>
                    <c:otherwise>
                        <div class="chart-list">
                            <c:forEach var="entry" items="${categorySpend}">
                                <div class="chart-row">
                                    <div class="chart-label"><span><c:out value="${entry.key}"/></span><strong>$ <fmt:formatNumber value="${entry.value}" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
                                    <div class="bar-track"><div class="bar-fill" style="width:<fmt:formatNumber value="${monthlyTotal > 0 ? (entry.value / monthlyTotal * 100) : 0}" maxFractionDigits="1" groupingUsed="false"/>%"></div></div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </article>

            <article class="panel renewal-panel">
                <div class="panel-heading">
                    <div><h2>Upcoming renewals</h2><p class="muted">Due within the next 7 days</p></div>
                    <span class="mini-count"><c:out value="${upcoming.size()}"/></span>
                </div>
                <c:choose>
                    <c:when test="${empty upcoming}">
                        <div class="empty-inline">No upcoming renewals in the next 7 days.</div>
                    </c:when>
                    <c:otherwise>
                        <div class="renewal-list">
                            <c:forEach var="item" items="${upcoming}">
                                <div class="renewal-row">
                                    <div class="renewal-avatar"><c:out value="${item.name.substring(0,1).toUpperCase()}"/></div>
                                    <div class="renewal-info"><strong><c:out value="${item.name}"/></strong><span><c:out value="${item.nextBillingDate}"/></span></div>
                                    <b>$ <fmt:formatNumber value="${item.amount}" minFractionDigits="2" maxFractionDigits="2"/></b>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </article>
        </section>

        <section class="panel subscriptions-panel">
            <div class="panel-heading table-heading">
                <div><h2>Your subscriptions</h2><p class="muted">Search, filter and manage your recurring plans</p></div>
                <span class="result-count"><c:out value="${subscriptions.size()}"/> shown</span>
            </div>
            <form method="get" action="/" class="filter-bar">
                <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="Search service or provider...">
                <select name="category">
                    <option value="All">All categories</option>
                    <option value="Entertainment" ${selectedCategory == 'Entertainment' ? 'selected' : ''}>Entertainment</option>
                    <option value="Education" ${selectedCategory == 'Education' ? 'selected' : ''}>Education</option>
                    <option value="Software" ${selectedCategory == 'Software' ? 'selected' : ''}>Software</option>
                    <option value="Shopping" ${selectedCategory == 'Shopping' ? 'selected' : ''}>Shopping</option>
                    <option value="Utilities" ${selectedCategory == 'Utilities' ? 'selected' : ''}>Utilities</option>
                    <option value="Other" ${selectedCategory == 'Other' ? 'selected' : ''}>Other</option>
                </select>
                <select name="status">
                    <option value="All">All statuses</option>
                    <option value="Active" ${selectedStatus == 'Active' ? 'selected' : ''}>Active</option>
                    <option value="Cancelled" ${selectedStatus == 'Cancelled' ? 'selected' : ''}>Cancelled</option>
                    <option value="Expired" ${selectedStatus == 'Expired' ? 'selected' : ''}>Expired</option>
                </select>
                <button class="button primary" type="submit">Apply filters</button>
                <a class="clear-link" href="/">Clear</a>
            </form>

            <c:choose>
                <c:when test="${empty subscriptions}">
                    <div class="empty-state"><div class="empty-symbol">＋</div><h3>No subscriptions found</h3><p>Add a plan or adjust your search filters.</p><a class="button primary" href="/subscriptions/new">Add subscription</a></div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table>
                            <thead><tr><th>SUBSCRIPTION</th><th>CATEGORY</th><th>PRICE</th><th>BILLING</th><th>NEXT RENEWAL</th><th>STATUS</th><th>ACTIONS</th></tr></thead>
                            <tbody>
                            <c:forEach var="s" items="${subscriptions}">
                                <tr>
                                    <td><div class="service-cell"><div class="service-avatar"><c:out value="${s.name.substring(0,1).toUpperCase()}"/></div><div><strong><c:out value="${s.name}"/></strong><small><c:out value="${s.provider}"/></small></div></div></td>
                                    <td><span class="category-tag"><c:out value="${s.category}"/></span></td>
                                    <td><strong>$ <fmt:formatNumber value="${s.amount}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                                    <td><c:out value="${s.billingCycle}"/></td>
                                    <td><c:out value="${s.nextBillingDate}"/></td>
                                    <td><span class="status-tag ${s.status == 'Active' ? 'is-active' : (s.status == 'Cancelled' ? 'is-cancelled' : 'is-expired')}"><c:out value="${s.status}"/></span></td>
                                    <td><div class="action-links"><a href="/subscriptions/edit/${s.id}">Edit</a><a href="/subscriptions/${s.id}/payments">Payments</a><form method="post" action="/subscriptions/delete/${s.id}" onsubmit="return confirm('Delete this subscription and its payment history?');"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"><button type="submit" class="delete-link">Delete</button></form></div></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
        <footer>SubTrack · Subscription management made clearer</footer>
    </main>
</div>
</body>
</html>
