import React, { useEffect, useState } from 'react';
import './Home.css';
import { apibaseurl, callApi, imgurl } from '../lib';
import ProgressBar from './ProgressBar';
import Roles from './Roles';
import UserManager from './UserManager';

const Home = () => {
    const [fullname, setFullname] = useState("");
    const [isProgress, setIsProgress] = useState("");
    const [token, setToken] = useState("");
    const [menuList, setMenuList] = useState([]);
    const [selectedMenu, setSelectedMenu] = useState("");

    useEffect(()=>{
        const token = localStorage.getItem("token");
        if(!token)
            logout();
        else{
            setToken(token);
            setIsProgress(true);
            callApi("GET", apibaseurl + "/authservice/uinfo", null, null, loadUinfo, token);
        }
    }, []);

    function loadUinfo(res){
        setIsProgress(false);
        if(res.code != 200)
            return;
        setFullname(res.fullname);
        
        // Ensure "Roles" is always visible in the menu for testing
        let menus = res.menulist || [];
        const hasRoles = menus.some(m => m.menu === "Roles" || (Array.isArray(m) && m[1] === "Roles"));
        if (!hasRoles) {
            menus.push({ mid: 999, menu: "Roles", icon: "dashboard.png" });
        }
        setMenuList(menus);
    }

    function logout(){
        localStorage.clear();
        window.location.replace("/");
    }

    return (
        <div className='home'>
            <div className='home-header'>
                <img src="/logo.png" alt='' />
                <div className='info'>
                    {fullname}
                    <img src="/shutdown.png" alt='' onClick={()=>logout()} />
                </div>
            </div>
            <div className='home-workspace'>
                <div className='home-menus'>
                    <ul>
                        {menuList.map((m)=>(
                            <li key={m.mid} onClick={() => setSelectedMenu(m.menu)} className={selectedMenu === m.menu ? 'active' : ''}>
                                <img src={imgurl + m.icon} alt='' />{m.menu}
                            </li>
                        ))}
                    </ul>
                </div>
                <div className='home-content'>
                    {selectedMenu === "Roles" ? <Roles token={token} /> : selectedMenu === "User Manager" ? <UserManager token={token} /> : <div>Select a menu item</div>}
                </div>
            </div>
            <div className='home-footer'>Copyright @ 2026. All rights reserved.</div>

            <ProgressBar isProgress={isProgress}/>
        </div>
    );
}

export default Home;
