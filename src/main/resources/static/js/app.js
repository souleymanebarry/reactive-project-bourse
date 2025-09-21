var curves = [];
const chart = new SmoothieChart();
chart.streamTo(document.getElementById("chart"), 500);
const colors = [
    {strokeStyle: 'rgba(255, 0, 0, 1)', fillStyle: 'rgba(255, 0, 0, 0.2)', lineWidth: 2},
    {
        strokeStyle: 'rgba(0,255, 0, 1)',
        fillStyle: 'rgba(0,255, 0, 0.2)',
        lineWidth: 2
    },

    {
        strokeStyle: 'rgba(0, 0, 255, 1)',
        fillStyle: 'rgba(0, 0, 255, 0.2)',
        lineWidth: 2
    }

];
function onConnect(btn,id) {
    if (curves[id] === undefined) {
        curves[id] = new TimeSeries();
        chart.addTimeSeries(curves[id],colorRandom());

        const url = `/api/v1/transactions/streamsCompanyTransactions/${id}`;
        const connection = new EventSource(url);
        console.log("connection: ",connection);
        connection.onmessage = function (event) {
            var transaction = JSON.parse(event.data);
            console.log("transaction: ", transaction);
            curves[id].append(new Date().getTime(), transaction.amount)
        };

        btn.style.background = '#FF0000';
    }

}

let index = -1;
function colorRandom() {
    ++index;
    console.log("index: ", index)
    if (index>= colors.length) {
        index = 0;
    }
    return colors[index];
}
