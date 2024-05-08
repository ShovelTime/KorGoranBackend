
const regex = new RegExp(/(?:screen)(\/)/g);
const urlstr = window.location.href;
const res = [...urlstr.matchAll(regex)];
if(res.length != 0)
{
    const new_url = urlstr.substring(0, res[res.length - 1].index + 6) + "/ws-swapper";

    const socket = new WebSocket(new_url);
    socket.addEventListener("open", (ev) => {
        socket.send(checkpointID);
    })
    socket.addEventListener("message", (ev) => {
        const dat = String(ev.data);
        const image_element = document.getElementById("image");
        image_element.src = dat;
    })

}


