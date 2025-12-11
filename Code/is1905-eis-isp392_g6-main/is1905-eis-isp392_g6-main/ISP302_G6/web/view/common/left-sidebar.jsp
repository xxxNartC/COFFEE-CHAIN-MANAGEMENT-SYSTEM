<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<style>
    /* Sidebar: keep scrollable but hide native scrollbars */
    .page-sidebar-inner.slimscroll {
        max-height: calc(100vh - 80px);
        overflow-y: auto;
        -ms-overflow-style: none; /* IE and Edge */
        scrollbar-width: none; /* Firefox */
    }
    .page-sidebar-inner.slimscroll::-webkit-scrollbar {
        display: none; /* Chrome, Safari, Opera */
        width: 0;
        height: 0;
    }

    /* Optional: allow visible focus outline for keyboard users */
    .page-sidebar-inner.slimscroll:focus { outline: none; }
</style>

<div class="page-sidebar">
    <div class="logo-box"><a href="#" class="logo-text">Connect</a><a href="#" id="sidebar-close"><i class="material-icons">close</i></a> <a href="#" id="sidebar-state"><i class="material-icons">adjust</i><i class="material-icons compact-sidebar-icon">panorama_fish_eye</i></a></div>
    <div class="page-sidebar-inner slimscroll">
        <ul class="accordion-menu">

           
            <c:forEach items="${modules}" var="mo">
            <li>
                <a href="#"><i class="material-icons"></i>${mo.moduleName}<i class="material-icons has-sub-menu">add</i></a>
                <ul class="sub-menu">
                    <c:forEach items="${mo.permissions}" var="per">
                    <li>
                        <a href="${pageContext.request.contextPath}${per.permissionPath}">${per.description}</a>
                    </li>
                    </c:forEach>
                </ul>
            </li>
            </c:forEach>    


        </ul>
    </div>
</div>
