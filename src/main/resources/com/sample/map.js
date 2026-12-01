var map = null;
var markers = [];
var routeLine = null;

function createMap() {
    if (map !== null) {
        return;
    }

    map = L.map("map").setView([32.7765, -79.9311], 11);

    L.tileLayer(
        "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
        {
            maxZoom: 19,
            attribution: "&copy; OpenStreetMap contributors"
        }
    ).addTo(map);
}

window.showLocations = function(locations) {
    createMap();

    markers.forEach(function(marker) {
        marker.remove();
    });

    markers = [];

    var bounds = L.latLngBounds();

    locations.forEach(function(location) {
        var position = [location.latitude, location.longitude];

        var marker = L.marker(position)
            .addTo(map)
            .bindPopup(location.address);

        markers.push(marker);
        bounds.extend(position);
    });

    if (locations.length === 1) {
        map.setView(
            [locations[0].latitude, locations[0].longitude],
            14
        );
    } else {
        map.fitBounds(bounds, { padding: [40, 40] });
    }
};

window.showRoute = function(routePoints, color) {
    if (routeLine !== null) {
        routeLine.remove();
    }

    routeLine = L.polyline(
        routePoints,
        {
            color: color || "blue",
            weight: 5
        }
    ).addTo(map);

    map.fitBounds(
        routeLine.getBounds(),
        { paddingTopLeft: [40, 80], paddingBottomRight: [40, 40] }
    );
};

// Pin shaped marker in a color, with a white dot in the middle
function pinIcon(color) {
    return L.divIcon({
        className: "pin-icon",
        html: '<svg width="30" height="40" viewBox="0 0 30 40">'
            + '<path d="M15 1C7.3 1 1 7.2 1 14.9 1 25.3 15 39 15 39s14-13.7 14-24.1C29 7.2 22.7 1 15 1z" fill="'
            + color + '" stroke="white" stroke-width="2"/>'
            + '<circle cx="15" cy="15" r="5" fill="white"/></svg>',
        iconSize: [30, 40],
        iconAnchor: [15, 39],
        tooltipAnchor: [0, -36]
    });
}

// Shows "you" as a dot and each shelter as a pin. The best match is green.
// places: [{latitude, longitude, kind: "you" | "best" | "shelter", label, alwaysShowLabel}]
window.showPlaces = function(places) {
    createMap();

    markers.forEach(function(marker) {
        marker.remove();
    });

    markers = [];

    var bounds = L.latLngBounds();

    places.forEach(function(place) {
        var position = [place.latitude, place.longitude];
        var marker;

        if (place.kind === "you") {
            marker = L.circleMarker(position, {
                radius: 9,
                color: "white",
                weight: 3,
                fillColor: "#0B3C5D",
                fillOpacity: 1
            });
        } else {
            marker = L.marker(position, {
                icon: pinIcon(place.kind === "best" ? "#15803D" : "#0B3C5D")
            });
        }

        marker.addTo(map);

        if (place.label) {
            marker.bindTooltip(place.label, {
                permanent: place.alwaysShowLabel === true,
                direction: place.kind === "you" ? "right" : "top",
                offset: place.kind === "you" ? [12, 0] : [0, 0],
                className: "place-label"
            });
        }

        markers.push(marker);
        bounds.extend(position);
    });

    if (places.length === 1) {
        map.setView([places[0].latitude, places[0].longitude], 14);
    } else {
        map.fitBounds(bounds, { paddingTopLeft: [40, 80], paddingBottomRight: [40, 40] });
    }
};
